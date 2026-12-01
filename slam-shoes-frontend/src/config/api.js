// Dirección base del BackEnd (Spring Boot).
//
// REFACTOR: Replace Magic Literal
// RAZON: Antes cada vista, componente y utilidad escribía a mano 'http://localhost:8080' (40 lugares): en Render las
// peticiones iban a la computadora de cada visitante y nada cargaba. Ahora la dirección vive aquí y se toma de la
// variable de entorno VITE_API_URL (se define al construir el sitio en Render); sin variable, usa localhost:8080
// para seguir trabajando en local sin configurar nada.
// RESPONSABLE: Integrante 4 - Estefanía (configuración de despliegue)
export const API_BASE = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/+$/, '');
