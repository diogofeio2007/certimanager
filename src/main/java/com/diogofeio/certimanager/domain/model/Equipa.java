package com.diogofeio.certimanager.domain.model;

import com.diogofeio.certimanager.domain.exception.RegraDeNegocioViolada;

import java.security.SecureRandom;
import java.util.UUID;


public class Equipa {
    private static final int TAMANHO = 6;
    private static final SecureRandom random = new SecureRandom();

    private final UUID idEquipa;
    private String designacao;
    private final String codigoAcesso;

    private Equipa(UUID idEquipa, String designacao, String codigoAcesso){
        this.idEquipa = idEquipa;
        this.designacao = designacao;
        this.codigoAcesso = codigoAcesso;
    }

    public static Equipa criar(String designacao){
        validarDesignacao(designacao);
        return new Equipa(gerarIdEquipa(), designacao.strip(), gerarCodigoAcesso());
    }

    public static Equipa reconstituir(UUID idEquipa, String designacao, String codigoAcesso){
        validarIdequipa(idEquipa);
        validarDesignacao(designacao);
        validarCodigoAcesso(codigoAcesso);
        return new Equipa(idEquipa, designacao.strip(), codigoAcesso);
    }
    public UUID getIdEquipa(){
        return idEquipa;
    }

    public void setDesignacao(String designacao) {
        validarDesignacao(designacao);
        this.designacao = designacao;
    }

    public String getDesignacao() {
        return designacao;
    }

    public String getCodigoAcesso() {
        return codigoAcesso;
    }

    private static String gerarCodigoAcesso(){
        StringBuilder codigo = new StringBuilder();

        for(int i = 0; i < TAMANHO; i++){
            codigo.append(random.nextInt(10));
        }

        return codigo.toString();
    }

    private static UUID gerarIdEquipa(){
        return UUID.randomUUID();
    }

    private static void validarDesignacao(String designacao){
        if(designacao == null || designacao.isBlank()){
            throw new RegraDeNegocioViolada("A designação da equipa não é válida!");
        }
    }

    private static void validarIdequipa(UUID idEquipa){
        if (idEquipa == null){
            throw new RegraDeNegocioViolada("O id da equipa não é válido!");
        }
    }

    private static void validarCodigoAcesso(String codigoAcesso){
        if(codigoAcesso == null || codigoAcesso.isBlank() || codigoAcesso.length() != 6 || !    codigoAcesso.matches("\\d{" + TAMANHO + "}")){
            throw new RegraDeNegocioViolada("O código de acesso não é válido!");
        }
    }
}
