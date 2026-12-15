# CDN para la portada de acceso

El criterio 10 de la entrega requiere evidencia del subdominio y del CDN. La imagen de la portada del panel de [Proyectos](./proyectos-actividades.md), vinculado a RF01 de los [requisitos del Sprint 1](../../../sprint-1/docs/01-analisis-de-sistema/03-requisitos-funcionales.md), se sirve desde Cloudflare Pages con una copia local para fallos de red.

## Criterios de aceptación

1. Al abrir Proyectos en Railway, la imagen carga desde `https://constructorasys-cdn.pages.dev/obra-acceso.webp` y el navegador muestra ese origen en la pestaña Red.
2. Si se bloquea el dominio del CDN y se recarga el panel, se muestra la imagen local.
3. El inicio de sesión sigue enviando sus solicitudes al servicio Spring Boot en Railway.

## Plan y tareas por capa

- Presentación. Publicar la imagen pública y actualizar la [hoja de estilos](../../interfaz/estilos/estilos.css) para superponer la imagen CDN sobre la copia local. Comprobar ambos orígenes en el navegador.
- Aplicación y dominio. El flujo de autenticación conserva sus casos de uso y reglas. Usar la [prueba de inicio de sesión](../../pruebas/jest/inicio-sesion.test.js) como regresión.
- Infraestructura. Cloudflare Pages entrega la [imagen pública](../../interfaz/imagenes/obra-acceso.webp). Spring Boot y MySQL se mantienen en el [entorno de Railway](./despliegue-sprint-3.md).

## Evidencia

El 15 de diciembre de 2026, `curl.exe` obtuvo HTTP 200, `Content-Type: image/webp` y `Server: cloudflare` para la URL pública. La comprobación dentro del panel de Railway queda pendiente del despliegue del cambio.
