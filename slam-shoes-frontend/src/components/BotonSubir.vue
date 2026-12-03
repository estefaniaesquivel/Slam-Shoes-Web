<template>
  <!-- Botón flotante (esquina inferior derecha) que regresa al inicio de la página; aparece al bajar -->
  <transition name="subir">
    <button
      v-if="visible" type="button" class="boton-subir" aria-label="Volver al inicio de la página"
      title="Volver arriba" @click="subir"
    >
      <i class="bi bi-arrow-up"></i>
    </button>
  </transition>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';

// Píxeles que hay que bajar antes de mostrar el botón
const UMBRAL = 300;
const visible = ref(false);

const actualizar = () => { visible.value = window.scrollY > UMBRAL; };
const subir = () => window.scrollTo({ top: 0, behavior: 'smooth' });

onMounted(() => {
  window.addEventListener('scroll', actualizar, { passive: true });
  actualizar();
});
onBeforeUnmount(() => window.removeEventListener('scroll', actualizar));
</script>

<style scoped>
.boton-subir {
  position: fixed;
  right: 1.25rem;
  bottom: 1.25rem;
  z-index: 1030;
  width: 48px;
  height: 48px;
  border: 0;
  border-radius: 50%;
  background: #dc3545;
  color: #fff;
  font-size: 1.4rem;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.5);
  cursor: pointer;
}
.boton-subir:hover { background: #bb2d3b; }
.subir-enter-active, .subir-leave-active { transition: opacity 0.2s, transform 0.2s; }
.subir-enter-from, .subir-leave-to { opacity: 0; transform: translateY(10px); }
</style>
