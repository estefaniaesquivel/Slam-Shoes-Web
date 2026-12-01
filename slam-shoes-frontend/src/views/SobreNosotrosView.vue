<template>
  <div class="bg-dark text-light min-vh-100 w-100 overflow-x-hidden d-flex flex-column">
    <NavbarPrincipal />

    <div class="flex-grow-1 container my-5" style="max-width: 900px;">
      <h1 class="seccion-titulo">Sobre nosotros</h1>
      <p class="lead text-light">
        Slam Shoes es una plataforma web de calzado deportivo de baloncesto desarrollada como un prototipo académico
        por estudiantes de la Licenciatura en Ingeniería en Software de la Facultad de Matemáticas de la Universidad
        Autónoma de Yucatán (UADY), para la asignatura Desarrollo de Aplicaciones Web. Nuestro objetivo es demostrar la
        implementación de una arquitectura distribuida moderna (FrontEnd, BackEnd, Broker de servicios y base de datos en
        la nube), combinando una experiencia de navegación intuitiva con un sistema de gestión de catálogo y pedidos.
      </p>

      <div id="aviso-legal" class="aviso border border-danger rounded-3 p-4 mt-5">
        <h2 class="h4 text-danger mb-3"><i class="bi bi-exclamation-triangle me-2"></i>Aviso Legal y de Prototipo Escolar</h2>
        <ul class="mb-0 ps-3">
          <li class="mb-3">
            <strong>Sin fines comerciales:</strong> Este sitio no es una tienda real ni realiza transacciones
            comerciales verdaderas. Los productos, inventarios, procesos de compra, pagos y envíos mostrados son
            simulados con fines estrictamente de prueba y evaluación académica. No se procesan pagos ni se efectúan
            entregas físicas, y no se debe ingresar información bancaria.
          </li>
          <li class="mb-3">
            <strong>Datos personales:</strong> Para probar el registro, el inicio de sesión y los pedidos se guardan el
            nombre, el correo, la contraseña (siempre cifrada, nunca en texto plano) y la dirección que el usuario
            escriba. Te recomendamos usar datos ficticios. Estos datos solo se usan para el funcionamiento del prototipo
            y no se comparten con terceros.
          </li>
          <li class="mb-3">
            <strong>Propiedad intelectual:</strong> Todas las marcas comerciales, logotipos, modelos de calzado, nombres
            de jugadores profesionales e imágenes exhibidas en este catálogo pertenecen a sus respectivos propietarios
            y titulares de derechos. Su uso dentro de Slam Shoes es exclusivamente ilustrativo y educativo, sin ánimo de
            lucro, y no implica afiliación, patrocinio ni respaldo de dichas marcas o personas. Si eres titular de
            derechos y deseas que retiremos algún contenido, escríbenos en el
            <a href="https://github.com/estefaniaesquivel/Slam-Shoes-Web" target="_blank" rel="noopener noreferrer">repositorio del proyecto</a>
            y lo retiraremos a la brevedad.
          </li>
          <li>
            <strong>Relación con la institución:</strong> Este es un proyecto de estudiantes. Se menciona a la UADY
            únicamente para indicar el contexto académico en que se desarrolló; no es un sitio oficial de la
            Universidad ni de la Facultad de Matemáticas, y su contenido no representa a la institución.
          </li>
        </ul>
      </div>
    </div>

    <CarritoComponent />
  </div>
</template>

<script setup>
import NavbarPrincipal from '@/components/NavbarPrincipal.vue';
import CarritoComponent from '@/components/CarritoComponent.vue';
</script>

<style scoped>
.aviso { background: rgba(255, 193, 7, 0.06); }
</style>
