
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>BoxPark | Iniciar sesión</title>
</head>
<body>
    <h1>Bienvenido a BoxPark</h1>
    <form method="post">
        <label for="usuario">Usuario</label>
        <input id="usuario" name="usuario" autocomplete="username" required>

        <label for="contrasena">Contraseña</label>
        <input id="contrasena" name="contrasena" type="password"
               autocomplete="current-password" required>

        <button type="submit">Ingresar</button>
    </form>
</body>
</html>