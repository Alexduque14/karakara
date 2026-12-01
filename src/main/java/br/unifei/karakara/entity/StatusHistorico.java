package br.unifei.karakara.entity;

/**
 * Estados de uma obra no diário (diagrama de máquina de estados, seção 6.4 do SRS).
 * O estado "Removida" é final: corresponde à exclusão do registro.
 */
public enum StatusHistorico {
    NAO_INICIADA, EM_ANDAMENTO, CONCLUIDA, AVALIADA
}
