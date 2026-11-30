package com.boxpark.app;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ParkingService {
    static final List<String> METHODS = List.of("Efectivo", "Yape", "Plin", "Tarjeta");
    private static final String STAYS = """
            SELECT s.id, s.plate, s.vehicle_type, s.spot_code, s.entered_at, s.exited_at, s.hourly,
                   TIMESTAMPDIFF(SECOND,s.entered_at,COALESCE(s.exited_at,NOW(6))) AS seconds,
                   ROUND(TIMESTAMPDIFF(SECOND,s.entered_at,COALESCE(s.exited_at,NOW(6)))*s.hourly/3600,2) AS estimate,
                   p.id AS payment_id, p.total, p.method, p.paid_at
            FROM stays s LEFT JOIN payments p ON p.stay_id=s.id
            """;
    private final JdbcTemplate db;

    ParkingService(JdbcTemplate db) {
        this.db = db;
    }

    Optional<Map<String, Object>> account(long id) {
        return db.queryForList("""
                SELECT id,username,display_name,role FROM employees WHERE id=? AND enabled
                """, id).stream().findFirst();
    }

    Optional<Long> authenticate(String username, String password) {
        if (username.length() > 32 || password.length() > 128) {
            return Optional.empty();
        }
        return db.queryForList("SELECT id,password_hash FROM employees WHERE username=? AND enabled", username)
                .stream().filter(row -> Passwords.matches(password, (String) row.get("password_hash")))
                .map(row -> ((Number) row.get("id")).longValue()).findFirst();
    }

    List<Map<String, Object>> rates() {
        return db.queryForList("SELECT * FROM rates ORDER BY vehicle_type");
    }

    List<Map<String, Object>> spots() {
        return db.queryForList("""
                SELECT p.code,p.size,p.enabled,v.plate,s.id AS stay_id
                FROM spots p LEFT JOIN stays s ON s.active_spot=p.code
                LEFT JOIN vehicles v ON v.id=s.vehicle_id ORDER BY p.code
                """);
    }

    List<Map<String, Object>> availableVehicles() {
        return db.queryForList("""
                SELECT v.id,v.plate,v.vehicle_type FROM vehicles v
                LEFT JOIN stays s ON s.active_vehicle=v.id
                WHERE v.enabled AND s.id IS NULL ORDER BY v.plate
                """);
    }

    Optional<Map<String, Object>> vehicle(long id) {
        return db.queryForList("SELECT * FROM vehicles WHERE id=?", id).stream().findFirst();
    }

    List<Map<String, Object>> vehicles(String search, String make, String color, String type, String status) {
        String like = "%" + search + "%";
        return db.queryForList("""
                SELECT v.*,s.spot_code,s.id AS stay_id FROM vehicles v
                LEFT JOIN stays s ON s.active_vehicle=v.id
                WHERE CONCAT_WS(' ',v.plate,v.vehicle_type,v.make,v.model,v.color,s.spot_code,
                    CONCAT('EST-',s.id)) LIKE ?
                  AND (?='' OR v.make=?)
                  AND (?='' OR v.color=?)
                  AND (?='' OR v.vehicle_type=?)
                  AND (?='' OR (?='active' AND v.enabled) OR (?='inactive' AND NOT v.enabled))
                ORDER BY v.enabled DESC,v.plate LIMIT 250
                """, like, make, make, color, color, type, type, status, status, status);
    }

    List<String> vehicleMakes() {
        return db.queryForList("SELECT DISTINCT make FROM vehicles ORDER BY make", String.class);
    }

    List<String> vehicleColors() {
        return db.queryForList("SELECT DISTINCT color FROM vehicles ORDER BY color", String.class);
    }

    List<Map<String, Object>> active() {
        return db.queryForList(STAYS + " WHERE s.exited_at IS NULL ORDER BY s.entered_at");
    }

    List<Map<String, Object>> history(String search) {
        return db.queryForList(STAYS + """
                 WHERE CONCAT_WS(' ',s.plate,s.vehicle_type,s.spot_code,CONCAT('EST-',s.id),s.entered_at) LIKE ?
                 ORDER BY s.entered_at DESC LIMIT 250
                """, "%" + search + "%");
    }

    List<Map<String, Object>> payments() {
        return db.queryForList(STAYS + " WHERE p.id IS NOT NULL ORDER BY p.paid_at DESC LIMIT 250");
    }

    Map<String, Object> summary() {
        return db.queryForMap("""
                SELECT (SELECT COUNT(*) FROM stays WHERE exited_at IS NULL) AS occupied,
                       (SELECT COUNT(*) FROM spots WHERE enabled) AS capacity,
                       (SELECT COALESCE(SUM(total),0) FROM payments WHERE paid_at>=CURDATE()) AS revenue,
                       (SELECT COUNT(*) FROM payments WHERE paid_at>=CURDATE()) AS payments
                """);
    }

    Map<String, Object> receipt(long id) {
        return required(db.queryForList("""
                SELECT p.id,p.total,p.tendered,p.tendered-p.total AS change_due,p.method,p.paid_at,
                       e.display_name,s.id AS stay_id,s.entered_at,s.exited_at,s.hourly,s.spot_code,
                       TIMESTAMPDIFF(SECOND,s.entered_at,s.exited_at) AS seconds,s.plate,s.vehicle_type
                FROM payments p JOIN stays s ON s.id=p.stay_id
                JOIN employees e ON e.id=p.paid_by WHERE p.id=?
                """, id), "Boleta no encontrada.");
    }

    List<Map<String, Object>> shifts(long employee, boolean admin) {
        return db.queryForList("""
                SELECT t.id,e.display_name,t.started_at,t.ended_at,
                 TIMESTAMPDIFF(SECOND,t.started_at,COALESCE(t.ended_at,NOW(6))) AS seconds
                FROM shifts t JOIN employees e ON e.id=t.employee_id
                WHERE (? OR t.employee_id=?) ORDER BY t.started_at DESC LIMIT 250
                """, admin, employee);
    }

    boolean onShift(long employee) {
        return Boolean.TRUE.equals(db.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM shifts WHERE active_employee=?)
                """, Boolean.class, employee));
    }

    List<Map<String, Object>> employees() {
        return db.queryForList("SELECT id,username,display_name,role,enabled FROM employees ORDER BY username");
    }

    @Transactional
    void saveVehicle(long id, String plate, String type, String make, String model, String color, String notes) {
        plate = plate.strip().toUpperCase(Locale.ROOT);
        if (!plate.matches("[A-Z0-9-]{3,12}")) {
            throw new IllegalArgumentException("Ingresa una placa de 3 a 12 caracteres.");
        }
        if (!db.queryForList("SELECT vehicle_type FROM rates WHERE vehicle_type=?", String.class, type).contains(type)) {
            throw new IllegalArgumentException("Selecciona una categoría válida.");
        }
        make = field(make, 50, "marca");
        model = field(model, 50, "modelo");
        color = field(color, 40, "color");
        notes = notes.strip();
        if (notes.length() > 250) {
            throw new IllegalArgumentException("Las observaciones admiten hasta 250 caracteres.");
        }
        try {
            if (id == 0) {
                db.update("INSERT INTO vehicles(plate,vehicle_type,make,model,color,notes) VALUES (?,?,?,?,?,?)",
                        plate, type, make, model, color, notes);
                return;
            }
            Map<String, Object> existing = lockVehicle(id);
            if (isActive(id) && (!plate.equals(existing.get("plate")) || !type.equals(existing.get("vehicle_type")))) {
                throw new IllegalArgumentException("Finaliza la estadía antes de cambiar la placa o categoría.");
            }
            db.update("UPDATE vehicles SET plate=?,vehicle_type=?,make=?,model=?,color=?,notes=? WHERE id=?",
                    plate, type, make, model, color, notes, id);
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException("Ya existe un vehículo con esa placa.");
        }
    }

    @Transactional
    void setVehicleEnabled(long id, boolean enabled) {
        lockVehicle(id);
        if (!enabled && isActive(id)) {
            throw new IllegalArgumentException("Finaliza la estadía antes de desactivar el vehículo.");
        }
        db.update("UPDATE vehicles SET enabled=? WHERE id=?", enabled, id);
    }

    @Transactional
    void enter(long vehicleId, String code, long employeeId) {
        Map<String, Object> vehicle = lockVehicle(vehicleId);
        Map<String, Object> spot = required(db.queryForList("SELECT * FROM spots WHERE code=? FOR UPDATE", code),
                "La plaza no existe.");
        if (!Boolean.TRUE.equals(vehicle.get("enabled")) || !Boolean.TRUE.equals(spot.get("enabled"))) {
            throw new IllegalArgumentException("El vehículo y la plaza deben estar habilitados.");
        }
        String type = (String) vehicle.get("vehicle_type");
        String size = (String) spot.get("size");
        boolean fits = switch (type) {
            case "Moto" -> size.equals("MOTO");
            case "Miniván", "Camioneta" -> size.equals("AMPLIA");
            default -> !size.equals("MOTO");
        };
        if (!fits) {
            throw new IllegalArgumentException("La plaza no es compatible con el tipo de vehículo.");
        }
        try {
            db.update("""
                    INSERT INTO stays(vehicle_id,plate,vehicle_type,spot_code,hourly,entered_by)
                    SELECT ?,?,?,?,hourly,? FROM rates WHERE vehicle_type=?
                    """, vehicleId, vehicle.get("plate"), type, code, employeeId, type);
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException("La plaza o el vehículo ya tiene una estadía activa.");
        }
    }

    @Transactional
    long checkout(long stayId, String method, BigDecimal tendered, long employeeId) {
        if (!METHODS.contains(method)) {
            throw new IllegalArgumentException("Selecciona un método de pago válido.");
        }
        Map<String, Object> stay = required(db.queryForList("""
                SELECT id FROM stays WHERE id=? AND exited_at IS NULL FOR UPDATE
                """, stayId), "La estadía ya está cerrada o no existe.");
        Map<String, Object> quote = db.queryForMap("""
                SELECT NOW(6) AS exit_time, ROUND(TIMESTAMPDIFF(SECOND,entered_at,NOW(6))*hourly/3600,2) AS total
                FROM stays WHERE id=?
                """, stay.get("id"));
        BigDecimal total = (BigDecimal) quote.get("total");
        BigDecimal received = tendered == null ? total : decimal(tendered, new BigDecimal("99999999.99"));
        if (received.compareTo(total) < 0) {
            throw new IllegalArgumentException("El importe recibido es menor al total actualizado: S/ " + total + ".");
        }
        db.update("UPDATE stays SET exited_at=? WHERE id=?", quote.get("exit_time"), stayId);
        db.update("INSERT INTO payments(stay_id,total,tendered,method,paid_by) VALUES (?,?,?,?,?)",
                stayId, total, received, method, employeeId);
        return db.queryForObject("SELECT id FROM payments WHERE stay_id=?", Long.class, stayId);
    }

    void updateRate(String type, BigDecimal hourly) {
        BigDecimal value = decimal(hourly, new BigDecimal("999.99"));
        if (value.signum() <= 0 || db.update("UPDATE rates SET hourly=? WHERE vehicle_type=?", value, type) == 0) {
            throw new IllegalArgumentException("Indica una tarifa positiva y una categoría existente.");
        }
    }

    @Transactional
    void shift(long employeeId, boolean start) {
        required(db.queryForList("SELECT id FROM employees WHERE id=? AND enabled FOR UPDATE", employeeId),
                "La cuenta no está activa.");
        if (start == onShift(employeeId)) {
            throw new IllegalArgumentException(start ? "Ya tienes una jornada abierta." : "No tienes una jornada abierta.");
        }
        if (start) {
            db.update("INSERT INTO shifts(employee_id) VALUES (?)", employeeId);
        } else {
            db.update("UPDATE shifts SET ended_at=NOW(6) WHERE active_employee=?", employeeId);
        }
    }

    void createEmployee(String username, String name, String password, String role) {
        username = username.strip().toLowerCase(Locale.ROOT);
        if (!username.matches("[a-z0-9._-]{3,32}") || password.length() < 8 || password.length() > 128
                || !List.of("ADMIN", "OPERATOR").contains(role)) {
            throw new IllegalArgumentException("Revisa el usuario, el rol y la contraseña de 8 a 128 caracteres.");
        }
        try {
            db.update("INSERT INTO employees(username,display_name,password_hash,role) VALUES (?,?,?,?)",
                    username, field(name, 90, "nombre"), Passwords.hash(password), role);
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException("Ese usuario ya existe.");
        }
    }

    @Transactional
    void setEmployeeEnabled(long id, long actor, boolean enabled) {
        if (id == actor) {
            throw new IllegalArgumentException("Tu cuenta debe permanecer activa.");
        }
        required(db.queryForList("SELECT id FROM employees WHERE id=? FOR UPDATE", id), "La cuenta no existe.");
        if (!enabled && onShift(id)) {
            throw new IllegalArgumentException("Cierra la jornada del empleado antes de desactivar su cuenta.");
        }
        db.update("UPDATE employees SET enabled=? WHERE id=?", enabled, id);
    }

    private Map<String, Object> lockVehicle(long id) {
        return required(db.queryForList("SELECT * FROM vehicles WHERE id=? FOR UPDATE", id),
                "El vehículo no existe.");
    }

    private boolean isActive(long id) {
        return Boolean.TRUE.equals(db.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM stays WHERE active_vehicle=?)
                """, Boolean.class, id));
    }

    private static Map<String, Object> required(List<Map<String, Object>> rows, String message) {
        return rows.stream().findFirst().orElseThrow(() -> new IllegalArgumentException(message));
    }

    private static String field(String text, int limit, String name) {
        text = text.strip();
        if (text.isEmpty() || text.length() > limit) {
            throw new IllegalArgumentException("Revisa el campo " + name + ".");
        }
        return text;
    }

    private static BigDecimal decimal(BigDecimal value, BigDecimal maximum) {
        if (value == null || value.signum() < 0 || value.compareTo(maximum) > 0 || value.scale() > 2) {
            throw new IllegalArgumentException("Ingresa un importe válido con hasta dos decimales.");
        }
        return value.setScale(2, RoundingMode.UNNECESSARY);
    }
}
