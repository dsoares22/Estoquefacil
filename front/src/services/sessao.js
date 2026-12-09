import { ref } from "vue";

// Aviso de "senha padrão" compartilhado entre as telas (reativo e salvo no navegador)
const CHAVE = "senhaPadrao";

function ler() {
  try {
    return localStorage.getItem(CHAVE) === "true";
  } catch {
    return false;
  }
}

export const senhaPadrao = ref(ler());

export function definirSenhaPadrao(valor) {
  senhaPadrao.value = Boolean(valor);
  try {
    if (senhaPadrao.value) localStorage.setItem(CHAVE, "true");
    else localStorage.removeItem(CHAVE);
  } catch {
    /* navegador sem localStorage: o aviso vale só para esta aba */
  }
}
