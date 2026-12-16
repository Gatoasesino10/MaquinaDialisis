package com.M.Dialisis.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.RepositoryTecnico;
import com.M.Dialisis.model.Tecnico;
import com.M.Dialisis.model.TecnicoService;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class TecnicoServiceTest {

    @Mock
    private RepositoryTecnico repo;

    @InjectMocks
    private TecnicoService service;

    @Test
    @DisplayName("Obtener todos los técnicos devuelve la lista completa del repositorio")
    public void getAllTecnicos_ExistenRegistros_RetornaLista() {
        //arrange
        Tecnico t1 = new Tecnico("TEC-01", "MAQ-01", true, true);
        Tecnico t2 = new Tecnico("TEC-02", "MAQ-02", false, true);
        when(repo.findAll()).thenReturn(Arrays.asList(t1, t2));

        //act
        List<Tecnico> resultado = service.getAllTecnicos();

        //assert
        assertEquals(2, resultado.size());
        verify(repo, times(1)).findAll();
    }

    @Test
    @DisplayName("Buscar técnico por ID existente devuelve el técnico esperado")
    public void getTecnico_IdExistente_RetornaTecnico() {
        //arrange
        Tecnico tecnico = new Tecnico("TEC-01", "MAQ-01", true, true);
        when(repo.getReferenceById("TEC-01")).thenReturn(tecnico);

        //act
        Tecnico resultado = service.getTecnico("TEC-01");

        //assert
        assertEquals("TEC-01", resultado.getId());
        assertEquals("MAQ-01", resultado.getIdMaquinaAsignada());
    }

    @Test
    @DisplayName("Añadir un técnico válido lo guarda en el repositorio y lo retorna")
    public void addTecnico_TecnicoValido_GuardaYRetorna() {
        //arrange
        Tecnico nuevo = new Tecnico("TEC-01", "MAQ-01", true, true);
        when(repo.saveAndFlush(nuevo)).thenReturn(nuevo);

        //act
        Tecnico guardado = service.addTecnico(nuevo);

        //assert
        assertEquals("TEC-01", guardado.getId());
        verify(repo, times(1)).saveAndFlush(nuevo);
    }

    @Test
    @DisplayName("Actualizar un técnico existente modifica sus datos y guarda los cambios")
    public void updateTecnico_TecnicoExistente_ActualizaCampos() {
        //arrange
        Tecnico existente = new Tecnico("TEC-01", "MAQ-01", false, false);
        Tecnico actualizado = new Tecnico("TEC-01", "MAQ-99", true, true);
        when(repo.getReferenceById("TEC-01")).thenReturn(existente);

        //act
        service.updateTecnico(actualizado);

        //assert
        assertEquals("MAQ-99", existente.getIdMaquinaAsignada());
        assertTrue(existente.isEstadoVia());
        assertTrue(existente.isAlimentacionOk());
        verify(repo, times(1)).saveAndFlush(existente);
    }

    @Test
    @DisplayName("Actualizar un técnico que no existe lanza EntityNotFoundException")
    public void updateTecnico_TecnicoInexistente_LanzaExcepcion() {
        //arrange
        Tecnico inexistente = new Tecnico("NO-EXISTE", "MAQ-01", true, true);
        when(repo.getReferenceById("NO-EXISTE")).thenThrow(EntityNotFoundException.class);

        //act & assert
        assertThrows(EntityNotFoundException.class, () -> service.updateTecnico(inexistente));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Eliminar técnico por ID desvincula sus máquinas asignadas antes de borrarlo")
    public void removeTecnicoID_TecnicoConMaquinas_DesvinculaYElimina() {
        //arrange
        Tecnico tecnico = new Tecnico("TEC-01", "MAQ-01", true, true);
        MaquinaDialisis maquina = new MaquinaDialisis();
        maquina.setId("MAQ-01");
        maquina.setTecnico(tecnico);

        List<MaquinaDialisis> lista = new ArrayList<>();
        lista.add(maquina);
        tecnico.setMaquinas(lista);

        when(repo.findById("TEC-01")).thenReturn(Optional.of(tecnico));

        //act
        service.removeTecnicoID("TEC-01");

        //assert
        assertNull(maquina.getTecnico());
        assertTrue(tecnico.getMaquinas().isEmpty());
        verify(repo, times(1)).saveAndFlush(tecnico);
        verify(repo, times(1)).delete(tecnico);
    }

    @Test
    @DisplayName("Eliminar técnico por ID inexistente no ejecuta borrado en base de datos")
    public void removeTecnicoID_IdInexistente_NoElimina() {
        //arrange
        when(repo.findById("NO-EXISTE")).thenReturn(Optional.empty());

        //act
        service.removeTecnicoID("NO-EXISTE");

        //assert
        verify(repo, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar técnico pasando null o técnico sin ID no realiza ninguna operación")
    public void removeTecnico_NuloOSinId_NoHaceNada() {
        //arrange
        Tecnico sinId = new Tecnico();

        //act
        service.removeTecnico(null);
        service.removeTecnico(sinId);

        //assert
        verify(repo, never()).findById(any());
        verify(repo, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar técnico pasando objeto válido elimina el registro")
    public void removeTecnico_ObjetoValido_EliminaCorrectamente() {
        //arrange
        Tecnico tecnico = new Tecnico("TEC-01", "MAQ-01", true, false);
        when(repo.findById("TEC-01")).thenReturn(Optional.of(tecnico));

        //act
        service.removeTecnico(tecnico);

        //assert
        assertFalse(tecnico.isAlimentacionOk());
        verify(repo, times(1)).delete(tecnico);
    }
}