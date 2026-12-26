package com.diogofeio.certimanager.application.usecase;

import com.diogofeio.certimanager.application.port.out.PasswordHasher;
import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.domain.exception.RegraDeNegocioViolada;
import com.diogofeio.certimanager.domain.model.Perfil;
import com.diogofeio.certimanager.domain.model.Utilizador;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RegistarFuncionarioTest {
    @Mock
    private UtilizadorRepository utilizadorRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private RegistarFuncionario registarFuncionario;

    @Test
    void deveRegistarFuncionarioComSucesso() {
        String nome = "Diogo Feio";
        String email = "diogo@email.pt";
        String password = "Password123";
        String passwordHash = "hash-simulado";

        when(passwordHasher.gerarHash(password)).thenReturn(passwordHash);
        when(utilizadorRepository.existePorEmail(email)).thenReturn(false);

        when(utilizadorRepository.guardar(any(Utilizador.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Utilizador resultado = registarFuncionario.executar(nome, email, password);

        assertNotNull(resultado);
        assertNotNull(resultado.getIdUtilizador());
        assertEquals(nome, resultado.getNome());
        assertEquals(email, resultado.getEmail());
        assertEquals(passwordHash, resultado.getPasswordHash());
        assertEquals(Perfil.FUNCIONARIO, resultado.getPerfil());
        assertNull(resultado.getIdEquipa());

        verify(passwordHasher, times(1)).gerarHash(password);
        verify(utilizadorRepository, times(1)).existePorEmail(email);
        verify(utilizadorRepository, times(1)).guardar(resultado);
    }

    @Test
    void deveRejeitarEmailDuplicado() {
        String nome = "Diogo Feio";
        String email = "diogo@email.pt";
        String password = "Password123";
        String passwordHash = "hash-simulado";

        when(passwordHasher.gerarHash(password)).thenReturn(passwordHash);
        when(utilizadorRepository.existePorEmail(email)).thenReturn(true);

        RegraDeNegocioViolada exception = assertThrows(RegraDeNegocioViolada.class, () -> {
            registarFuncionario.executar(nome, email, password);

        });
        assertEquals("O email já existe!", exception.getMessage());

        verify(passwordHasher, times(1)).gerarHash(password);
        verify(utilizadorRepository, times(1)).existePorEmail(email);
        verify(utilizadorRepository, never()).guardar(any(Utilizador.class));
    }

    @Test
    void deveRejeitarPasswordInvalida(){
        String nome = "Diogo Feio";
        String email = "diogo@email.pt";
        String password = "123";

        RegraDeNegocioViolada exception = assertThrows(RegraDeNegocioViolada.class, () -> {
            registarFuncionario.executar(nome, email, password);
        });
        assertEquals("A password deve conter pelo menos 8 caracteres!", exception.getMessage());

        verifyNoInteractions(passwordHasher, utilizadorRepository);

    }
}
