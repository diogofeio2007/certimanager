package com.diogofeio.certimanager.domain.model;

import com.diogofeio.certimanager.domain.exception.AcessoNegado;
import com.diogofeio.certimanager.domain.exception.RegraDeNegocioViolada;

import java.nio.channels.AcceptPendingException;
import java.util.Locale;
import java.util.UUID;

public class Utilizador {
    private final UUID idUtilizador;
    private String nome;
    private String email;
    private String passwordHash;
    private Perfil perfil;
    private UUID idEquipa;

    private Utilizador(UUID idUtilizador, String nome, String email, String passwordHash, Perfil perfil, UUID idEquipa){
        this.idUtilizador = idUtilizador;
        this.nome = nome;
        this.email = email;
        this.passwordHash = passwordHash;
        this.perfil = perfil;
        this.idEquipa = idEquipa;
    }

    private static Utilizador criar(UUID idUtilizador, String nome, String email, String passwordHash, Perfil perfil, UUID idEquipa){
        validarNome(nome);
        validarEmail(email);
        validarPassword(passwordHash);
        validarPerfil(perfil);
        if(perfil != Perfil.FUNCIONARIO){
            validarIdEquipa(idEquipa);
        }
        return new Utilizador(idUtilizador, nome.strip(), email.strip().toLowerCase(Locale.ROOT), passwordHash, perfil, idEquipa);
    }

    public static Utilizador criarFuncionario(String nome, String email, String passwordHash){
        return criar(gerarIdUtilizador(), nome, email, passwordHash, Perfil.FUNCIONARIO, null);
    }

    public static Utilizador criarChefe(String nome, String email, String passwordHash, UUID idEquipa){
        return criar(gerarIdUtilizador(), nome, email, passwordHash, Perfil.CHEFE_EQUIPA, idEquipa);
    }

    public static Utilizador reconstituir(UUID idUtilizador, String nome, String email, String passwordHash, Perfil perfil, UUID idEquipa){
        validarIdUtilizador(idUtilizador);
        return criar(idUtilizador, nome, email, passwordHash, perfil, idEquipa);
    }

    public void aderirEquipa(UUID idEquipa){
        if(this.perfil != Perfil.FUNCIONARIO){
            throw new RegraDeNegocioViolada("Apenas um funcionário pode aderir a uma equipa!");
        }
        if(this.idEquipa != null){
            throw new RegraDeNegocioViolada("O funcionário já pertence a uma equipa!");
        }
        validarIdEquipa(idEquipa);
        this.idEquipa = idEquipa;
    }

    public void alterarPasswordHash(String novaPasswordHash){
        this.passwordHash = novaPasswordHash;
    }

    public boolean utilizadorEChefe(){
        return this.perfil.equals(Perfil.CHEFE_EQUIPA);
    }

    public boolean temAcessoAosCertificadosDe(Utilizador utilizador){
        if(this.perfil.equals(Perfil.CHEFE_EQUIPA)){
            if(this.idEquipa.equals(utilizador.idEquipa)){
                return true;
            }
            throw new AcessoNegado("O utilizador não tem acesso a equipa!");
        }
        throw new AcessoNegado("O utilizador não é chefe de equipa!");
    }

    private static UUID gerarIdUtilizador(){
        return UUID.randomUUID();
    }

    public UUID getIdUtilizador() {
        return idUtilizador;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        validarNome(nome);
        this.nome = nome.strip();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        validarEmail(email);
        this.email = email.strip().toLowerCase(Locale.ROOT);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public UUID getIdEquipa() {
        return idEquipa;
    }

    private static void validarIdUtilizador(UUID idUtilizador){
        if(idUtilizador == null){
            throw new RegraDeNegocioViolada("O id do utilizador não é válido!");
        }
    }

    private static void validarNome(String nome){
        if(nome == null || nome.isBlank()){
            throw new RegraDeNegocioViolada("O nome do utilizador não é válido!");
        }
    }

    private static void validarEmail(String email){
        if(email == null || email.isBlank() || !email.contains("@")){
            throw new RegraDeNegocioViolada("O email do utilizador não é válido!");
        }
    }

    private static void validarPassword(String passwordHash){
        if(passwordHash == null || passwordHash.isBlank()){
            throw new RegraDeNegocioViolada("A password do utilizador não é válida!");
        }
    }

    private static void validarPerfil(Perfil perfil){
        if(perfil == null){
            throw new RegraDeNegocioViolada("O utilizador deve ter um tipo de perfil!");
        }
    }

    private static void validarIdEquipa(UUID idEquipa){
        if(idEquipa == null){
            throw new RegraDeNegocioViolada("O id da equipa não é válido!");
        }
    }
}
