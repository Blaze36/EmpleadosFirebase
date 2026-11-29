# EmpleadosFirebase

CRUD de empleados con Java y Android Studio conectado a Firebase Realtime Database.

## Requisitos
- Android Studio
- Android SDK (API 24+)
- Un proyecto de Firebase

## Configuración
1. Crea un proyecto en Firebase Console.
2. Registra una app Android con el paquete `com.example.empleados`.
3. Descarga `google-services.json` y ponlo en `app/google-services.json`.
4. Crea Realtime Database en modo de prueba con el nodo `empleados`.
5. Reglas:
```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```
6. Abre la carpeta en Android Studio, espera a Gradle y ejecuta.

## Funciones
- Crear, leer, actualizar y eliminar empleados.
- Lista en tiempo real con `addValueEventListener`.
- Búsqueda por nombre o departamento.
- Validaciones de campos obligatorios, correo, teléfono y salario.
- Confirmación antes de eliminar.
- Aviso de sin conexión.

## Campos de Empleado
`id`, `nombre`, `apellido`, `puesto`, `departamento`, `correo`, `telefono`, `salario`, `fechaIngreso`.

## Seguridad
No subas `google-services.json` ni claves a GitHub. Ya está en `.gitignore`.
