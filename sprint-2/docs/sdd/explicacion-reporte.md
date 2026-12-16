# Explicación del reporte de avance con IA

Extiende [RF14 y RF15](../../../sprint-1/docs/01-analisis-de-sistema/03-requisitos-funcionales.md) y reutiliza el [centro de reportes](./reportes-panel.md). El usuario puede solicitar una explicación breve del resumen de Proyectos y avance.

## Criterios de aceptación

- El botón «Explicar este reporte» está disponible para un reporte de Proyectos con datos. La API comprueba los mismos permisos y aplica los mismos filtros que la consulta del reporte.
- La explicación se muestra como texto en español. Workers AI recibe los indicadores consolidados y, al filtrar una sola obra, el porcentaje de avance físico que aparece en el gráfico si está disponible. La solicitud excluye nombres e identificadores de obras.
- Sin credenciales o ante un fallo del proveedor, se informa que la explicación no está disponible y se puede seguir consultando el reporte. El resultado anterior se descarta al cambiar la consulta.

## Plan por capas y tareas

- [x] Presentación. Añadir el botón y la respuesta en [Reportes](../../interfaz/scripts/reportes.js), con la ruta POST en el [contrato OpenAPI](../../interfaz/api/openapi.yaml).
- [x] Aplicación. Reutilizar `ConsultarCentroReportes` y definir el puerto [ExplicarIndicadores](../../modulos/com/constructora/modulos/reportes/aplicacion/ExplicarIndicadores.java).
- [x] Dominio. Reutilizar [CentroReportes.Indicador](../../modulos/com/constructora/modulos/reportes/dominio/CentroReportes.java) como entrada y los permisos de Proyectos.
- [x] Infraestructura. Implementar [el cliente de Workers AI](../../modulos/com/constructora/modulos/reportes/infraestructura/ExplicarIndicadoresCloudflare.java) con HTTPS y tiempos de espera.
- [x] Pruebas. Ejecutar Maven, validar el contrato y probar el endpoint con H2 sin credenciales.
- [ ] Verificar una explicación real en el navegador con credenciales de Workers AI.

## Configuración y verificación

Configurar `CLOUDFLARE_ACCOUNT_ID` y `CLOUDFLARE_AI_TOKEN` como variables del servidor. El token usa permisos de Workers AI en la cuenta indicada. [Creación del token](https://developers.cloudflare.com/workers-ai/get-started/rest-api/).

Abrir **Reportes → Proyectos y avance**, elegir una obra con avance y pulsar **Explicar este reporte**. Comparar las cifras de la respuesta con el reporte. Si el proveedor no está configurado, verificar que el mensaje de indisponibilidad aparece sin afectar la consulta.

- `node --check sprint-2/interfaz/scripts/reportes.js` terminó correctamente.
- `npm --prefix sprint-2 test -- pruebas/jest/openapi.test.js` pasó las dos pruebas del contrato.
- `mvn -B -f sprint-2/pom.xml clean package` compiló con destino Java 17 y pasó las 15 pruebas JUnit.
- Sobre el JAR local con H2 en memoria, una sesión de Proyectos recibió HTTP 400 para un reporte vacío y HTTP 503 con un reporte válido sin credenciales de Workers AI.
