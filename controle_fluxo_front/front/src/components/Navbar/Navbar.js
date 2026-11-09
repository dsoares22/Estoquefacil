import { useRouter } from "vue-router";
import { definirSenhaPadrao } from "../../services/sessao";
export default {
  setup() {
    const router = useRouter();
    function sair() {
      localStorage.removeItem("token");
      localStorage.removeItem("tenantId");
      localStorage.removeItem("usuarioId");
      localStorage.removeItem("nome");
      localStorage.removeItem("perfil");
      definirSenhaPadrao(false);
      router.replace("/login");
    }
    const isAdmin = localStorage.getItem("perfil") === "ADMIN";
    return { sair, isAdmin };
  },
};
