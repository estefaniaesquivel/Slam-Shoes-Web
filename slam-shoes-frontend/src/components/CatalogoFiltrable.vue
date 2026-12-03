<template>
  <!-- Rejilla de productos con buscador y barra de filtros (tallas y colores) desplegable a la izquierda -->
  <div>
    <div class="d-flex flex-wrap align-items-center gap-2 mb-4">
      <button v-if="filtros" type="button" class="btn btn-outline-light" @click="abierto = !abierto">
        <i class="bi bi-sliders me-1"></i>Filtros
        <span v-if="totalFiltros" class="badge bg-danger ms-1">{{ totalFiltros }}</span>
      </button>

      <!-- Conteo junto al botón de filtros: SIEMPRE coincide con las tarjetas que se ven en la rejilla.
           Si alguno está agotado se aclara cuántos tienen existencia (antes solo se mostraba ese número y
           parecía que faltaban tenis: 100 tarjetas y "98 en existencia"). -->
      <span class="text-light small conteo-existencia">
        <strong>{{ filtrados.length }}</strong> tenis
        <span v-if="agotados > 0" class="text-secondary">
          · {{ enExistencia }} en existencia · {{ agotados }} {{ agotados === 1 ? 'agotado' : 'agotados' }}
        </span>
      </span>

      <div v-if="buscador" class="input-group buscador">
        <span class="input-group-text bg-black text-secondary border-secondary"><i class="bi bi-search"></i></span>
        <input
          v-model="texto" type="search" class="form-control bg-black text-light border-secondary"
          placeholder="Buscar por nombre, marca o modelo..." aria-label="Buscar en esta página"
        />
      </div>

    </div>

    <div class="d-flex flex-column flex-lg-row gap-4 align-items-lg-start">
      <div v-if="filtros && abierto" class="columna-filtros">
        <PanelFiltros v-model:tallas="tallasSel" v-model:colores="coloresSel" @limpiar="limpiar" />
      </div>

      <div class="flex-grow-1 w-100">
        <div v-if="filtrados.length === 0" class="text-center text-muted py-5">
          <p class="mb-2">{{ productos.length === 0 ? vacio : 'Ningún producto coincide con lo que buscas.' }}</p>
          <button v-if="productos.length > 0" type="button" class="btn btn-outline-light btn-sm" @click="limpiar(true)">Quitar búsqueda y filtros</button>
        </div>

        <div v-else class="row g-4">
          <div v-for="p in visibles" :key="p.idProducto" class="col-6" :class="abierto && filtros ? 'col-md-4 col-xl-3' : 'col-md-3'">
            <ProductoCardCatalogo :producto="p" :subtitulo="p.subtitulo || ''" />
          </div>
        </div>

        <!-- Paginación "Ver más": se muestran por tandas para que la página cargue rápido con 100 tenis -->
        <div v-if="filtrados.length > visibles.length" class="text-center mt-4">
          <button type="button" class="btn btn-outline-light px-4" @click="mostrarMas">
            Ver más <span class="text-secondary">({{ visibles.length }} de {{ filtrados.length }})</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import PanelFiltros from '@/components/PanelFiltros.vue';
import ProductoCardCatalogo from '@/components/ProductoCardCatalogo.vue';
import { cargarVariantes, variantesDe, variantesCargadas } from '@/utils/variantes.js';
import { coincideTexto } from '@/utils/busqueda.js';

const props = defineProps({
  productos: { type: Array, default: () => [] },
  buscador: { type: Boolean, default: true },
  filtros: { type: Boolean, default: true },
  vacio: { type: String, default: 'Aún no hay tenis registrados aquí.' },
  // Tenis que se muestran por tanda; el botón "Ver más" agrega otra tanda
  porTanda: { type: Number, default: 12 }
});

const texto = ref('');
const tallasSel = ref([]);
const coloresSel = ref([]);
const abierto = ref(false);

cargarVariantes();

const totalFiltros = computed(() => tallasSel.value.length + coloresSel.value.length);

const coincideVariante = (p) => {
  if (totalFiltros.value === 0) return true;
  // Debe existir una variante con stock que cumpla la talla Y el color elegidos
  return variantesDe(p.idProducto).some((v) =>
    (tallasSel.value.length === 0 || tallasSel.value.some((t) => Number(t) === Number(v.talla))) &&
    (coloresSel.value.length === 0 || coloresSel.value.includes(v.color))
  );
};

const filtrados = computed(() => {
  // Mientras llegan las variantes no se descarta nada por talla/color
  const aplicarVariantes = variantesCargadas.value;
  return props.productos.filter((p) =>
    coincideTexto(p, texto.value) && (!aplicarVariantes || coincideVariante(p))
  );
});

const limite = ref(props.porTanda);
const visibles = computed(() => filtrados.value.slice(0, limite.value));
const mostrarMas = () => { limite.value += props.porTanda; };
// Al cambiar búsqueda o filtros se vuelve a la primera tanda
watch([texto, tallasSel, coloresSel], () => { limite.value = props.porTanda; });

// REFACTOR: Replace Temp with Query (el conteo ya no contradice a la rejilla)
// RAZON: Antes el contador mostraba solo los tenis con alguna talla con stock ("98 tenis en existencia") mientras la
// rejilla dibujaba los 100 productos activos, así que parecía que dos tenis no se contaban. Ahora el número principal es
// filtrados.length (lo que realmente se ve) y, aparte, se aclara cuántos tienen existencia y cuántos están agotados.
// RESPONSABLE: Integrante 4 - Estefanía
// Con las variantes cargadas se cuentan los tenis que tienen alguna talla con stock; mientras llegan, se asume que todos.
const enExistencia = computed(() =>
  variantesCargadas.value ? filtrados.value.filter((p) => variantesDe(p.idProducto).length > 0).length : filtrados.value.length
);
const agotados = computed(() => filtrados.value.length - enExistencia.value);

function limpiar(tambienTexto = false) {
  tallasSel.value = [];
  coloresSel.value = [];
  if (tambienTexto === true) texto.value = '';
}
</script>

<style scoped>
.buscador { max-width: 420px; }
.conteo-existencia { white-space: nowrap; }
.columna-filtros { flex: 0 0 270px; width: 270px; max-width: 100%; }
@media (max-width: 991.98px) { .columna-filtros { width: 100%; flex-basis: auto; } }
</style>
