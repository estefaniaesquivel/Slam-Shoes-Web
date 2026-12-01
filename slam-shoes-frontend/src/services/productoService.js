import axios from 'axios';
import { API_BASE } from '@/config/api.js';

// La URL apunta al backend de Spring Boot 
const API_URL = `${API_BASE}/api/productos`;

export default {
  // Método para obtener todos los productos 
  obtenerProductos() {
    return axios.get(API_URL);
  },

  // Método por si el administrador quiere registrar un nuevo producto
  crearProducto(producto) {
    return axios.post(API_URL, producto);
  }
};