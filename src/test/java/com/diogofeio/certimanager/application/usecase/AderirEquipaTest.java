package com.diogofeio.certimanager.application.usecase;

import com.diogofeio.certimanager.application.port.out.EquipaRepository;
import com.diogofeio.certimanager.application.port.out.UtilizadorRepository;
import com.diogofeio.certimanager.domain.exception.NaoEncontrado;
import com.diogofeio.certimanager.domain.exception.RegraDeNegocioViolada;
import com.diogofeio.certimanager.domain.model.Equipa;
import com.diogofeio.certimanager.domain.model.Perfil;
import com.diogofeio.certimanager.domain.model.Utilizador;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AderirEquipaTest {
    @Mock
    private UtilizadorRepository utilizadorRepository;

    @Mock
    private EquipaRepository equipaRepository;

    @InjectMocks
    private AderirEquipa aderirEquipa;

    @Test
    void deveAderirEquipaComSucesso(){
        Utilizador utilizador = Utilizador.criarFuncionario("Diogo Feio", "diogo@email.pt", "hash-simulado");
        Equipa equipa = Equipa.criar("Desenvolvimento");

        UUID idUtilizador = utilizador.getIdUtilizador();
        String codigoAcesso = equipa.getCodigoAcesso();

        when(utilizadorRepository.procurarPorId(idUtilizador)).thenReturn(Optional.of(utilizador));
        when(equipaRepository.procurarPorCodigoAcesso(codigoAcesso)).thenReturn(Optional.of(equipa));
        when(utilizadorRepository.guardar(any(Utilizador.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Utilizador resultado = aderirEquipa.executar(idUtilizador, codigoAcesso);

        assertNotNull(resultado);
        assertEquals(equipa.getIdEquipa(), resultado.getIdEquipa());
        assertEquals(utilizador.getIdUtilizador(), resultado.getIdUtilizador());

        verify(utilizadorRepository, times(1)).procurarPorId(idUtilizador);
        verify(equipaRepository, times(1)).procurarPorCodigoAcesso(codigoAcesso);
        verify(utilizadorRepository, times(1)).guardar(resultado);
    }

    @Test
    void deveRejeitarUtilizadorInexistente(){
        UUID idUtilizador = UUID.randomUUID();
        String codigoAcesso = "123456";

        when(utilizadorRepository.procurarPorId(idUtilizador)).thenReturn(Optional.empty());

        NaoEncontrado exception = assertThrows(NaoEncontrado.class, () -> {
            aderirEquipa.executar(idUtilizador, codigoAcesso);
        });
        assertEquals("Nenhum utilizador encontrado!", exception.getMessage());

        verify(utilizadorRepository, times(1)).procurarPorId(idUtilizador);
        verify(utilizadorRepository, never()).guardar(any(Utilizador.class));
        verifyNoInteractions(equipaRepository);
    }

    @Test
    void deveRejeitarEquipaInexistente(){
        Utilizador utilizador = Utilizador.criarFuncionario(
                "Diogo Feio",
                "diogo@email.pt",
                "hash-simulado"
        );
        UUID idUtilizador = utilizador.getIdUtilizador();
        String codigoAcesso = "123456";


        when(utilizadorRepository.procurarPorId(idUtilizador)).thenReturn(Optional.of(utilizador));

        when(equipaRepository.procurarPorCodigoAcesso(codigoAcesso)).thenReturn(Optional.empty());
        NaoEncontrado exception = assertThrows(NaoEncontrado.class, () -> {
           aderirEquipa.executar(idUtilizador, codigoAcesso);
        });
        assertEquals("Nenhuma equipa encontrada!", exception.getMessage());
        assertNull(utilizador.getIdEquipa());

        verify(utilizadorRepository, times(1)).procurarPorId(idUtilizador);
        verify(equipaRepository, times(1)).procurarPorCodigoAcesso(codigoAcesso);
        verify(utilizadorRepository, never()).guardar(any(Utilizador.class));
    }

    @Test
    void deveRejeitarFuncionarioComEquipa(){
        Utilizador utilizador = Utilizador.reconstituir(
                UUID.randomUUID(),
                "Diogo Feio",
                "diogo@email.pt",
                "hash-simulado",
                Perfil.FUNCIONARIO,
                UUID.randomUUID()
        );
        Equipa equipa = Equipa.criar("Desenvolvimento");
        UUID idUtilizador = utilizador.getIdUtilizador();
        String codigoAcesso = equipa.getCodigoAcesso();

        when(utilizadorRepository.procurarPorId(idUtilizador)).thenReturn(Optional.of(utilizador));
        when(equipaRepository.procurarPorCodigoAcesso(codigoAcesso)).thenReturn(Optional.of(equipa));

        RegraDeNegocioViolada exception = assertThrows(RegraDeNegocioViolada.class, () -> {
            aderirEquipa.executar(idUtilizador, codigoAcesso);
        });
        assertEquals("O funcionário já pertence a uma equipa!", exception.getMessage());

        verify(utilizadorRepository, times(1)).procurarPorId(idUtilizador);
        verify(equipaRepository, times(1)).procurarPorCodigoAcesso(codigoAcesso);
        verify(utilizadorRepository, never()).guardar(any(Utilizador.class));
    }

    @Test
    void deveRejeitarAdesaoDeChefe(){
        Utilizador utilizador = Utilizador.reconstituir(
                UUID.randomUUID(),
                "Diogo Feio",
                "diogo@email.pt",
                "hash-simulado",
                Perfil.CHEFE_EQUIPA,
                UUID.randomUUID()
        );
        Equipa equipa = Equipa.criar("Desenvolvimento");
        UUID idUtilizador = utilizador.getIdUtilizador();
        String codigoAcesso = equipa.getCodigoAcesso();

        when(utilizadorRepository.procurarPorId(idUtilizador)).thenReturn(Optional.of(utilizador));
        when(equipaRepository.procurarPorCodigoAcesso(codigoAcesso)).thenReturn(Optional.of(equipa));

        RegraDeNegocioViolada exception = assertThrows(RegraDeNegocioViolada.class, () -> {
            aderirEquipa.executar(idUtilizador, codigoAcesso);
        });
        assertEquals("Apenas um funcionário pode aderir a uma equipa!", exception.getMessage());

        verify(utilizadorRepository, times(1)).procurarPorId(idUtilizador);
        verify(equipaRepository, times(1)).procurarPorCodigoAcesso(codigoAcesso);
        verify(utilizadorRepository, never()).guardar(any(Utilizador.class));
    }
}
