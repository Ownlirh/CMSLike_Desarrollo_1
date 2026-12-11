# Panel Angular de CMSLike

El listado de páginas de `/admin/DashBoardAdminCMSPanel` usa Angular. Spring Boot sirve los recursos estáticos bajo `/admin/angular/` y conserva la autenticación, la autorización y la protección CSRF. Docker Compose empaqueta ambos componentes y deja la aplicación en un solo origen.

Para probar el flujo completo desde la raíz del repositorio, ejecuta `./scripts/iniciar-demo.sh` y entra al panel desde la URL del backend. Las pantallas del editor, historial y revisión siguen en Thymeleaf y usan la misma sesión.

Con Node.js 24, verifica el frontend desde esta carpeta:

```bash
npm ci
npm test -- --watch=false
npm run build
```
