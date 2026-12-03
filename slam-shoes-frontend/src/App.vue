<template>
  <!-- Aquí se inyecta la vista de cada ruta -->
  <router-view />
  <!-- Pie de página compartido por todas las vistas (incluye el aviso de prototipo escolar) -->
  <PieSitio />
  <!-- Botón flotante para volver al inicio de la página -->
  <BotonSubir />
</template>

<script>
import PieSitio from '@/components/PieSitio.vue';
import BotonSubir from '@/components/BotonSubir.vue';

export default {
  name: 'App',
  components: { PieSitio, BotonSubir }
}
</script>

<!--PARA PRENDER EL SERVIDOR PRIMERO
cd slam-shoes-frontend LUEGO
npm run dev
le pican al link (Local: http://...) que les aparece en la terminal y listo
-->
