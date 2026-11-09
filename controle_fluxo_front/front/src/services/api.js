import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "/api/v1",
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  // A empresa e o usuário são lidos do token pelo backend; só o token é enviado
  if (token && config.url !== "/auth/login") {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Token ausente, inválido ou expirado: limpa a sessão e volta para o login
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const isLogin = error.config?.url === "/auth/login";
    if (error.response?.status === 401 && !isLogin) {
      ["token", "tenantId", "usuarioId", "nome", "perfil", "senhaPadrao"].forEach((k) =>
        localStorage.removeItem(k),
      );
      if (window.location.pathname !== "/login") {
        window.location.assign("/login");
      }
    }
    return Promise.reject(error);
  },
);

export default api;
