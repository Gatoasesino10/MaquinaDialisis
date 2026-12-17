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

import com.M.Dialisis.model.Historial;
import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PacienteService;
import com.M.Dialisis.model.PersonalSanitario;
import com.M.Dialisis.model.RepositoryMaquinaDialisis;
import com.M.Dialisis.model.RepositoryPaciente;
import com.M.Dialisis.model.RepositoryPersonalSanitario;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class PacienteServiceTest {

    @Mock
    private RepositoryPaciente repositoryPaciente;

    @Mock
    private RepositoryMaquinaDialisis repositoryMaquinaDialisis;

    @Mock
    private RepositoryPersonalSanitario repositoryPersonalSanitario;

    @InjectMocks
    private PacienteService service;

    @Test
    @DisplayName("Obtener todos los pacientes devuelve la lista completa del repositorio")
    public void getAllPacientes_ExistenRegistros_RetornaLista() {
        //arrange
        Paciente p1 = new Paciente("11111111A", 70.0f, 71.5f, 1.80f, 60, "M", "RAPIDO", false);
        Paciente p2 = new Paciente("22222222B", 55.0f, 56.0f, 1.62f, 45, "F", "LENTO", true);
        when(repositoryPaciente.findAll()).thenReturn(Arrays.asList(p1, p2));

        //act
        List<Paciente> resultado = service.getAllPacientes();

        //assert
        assertEquals(2, resultado.size());
        verify(repositoryPaciente, times(1)).findAll();
    }

    @Test
    @DisplayName("Buscar paciente por DNI existente devuelve el paciente esperado")
    public void getPaciente_DniExistente_RetornaPaciente() {
        //arrange
        Paciente paciente = new Paciente("11111111A", 70.0f, 71.5f, 1.80f, 60, "M", "RAPIDO", false);
        when(repositoryPaciente.getReferenceById("11111111A")).thenReturn(paciente);

        //act
        Paciente resultado = service.getPaciente("11111111A");

        //assert
        assertEquals("11111111A", resultado.getDni());
        assertEquals("RAPIDO", resultado.getRutinaActual());
    }

    @Test
    @DisplayName("Añadir un paciente válido lo guarda en el repositorio y lo retorna")
    public void addPaciente_PacienteValido_GuardaYRetorna() {
        //arrange
        Paciente nuevo = new Paciente("11111111A", 70.0f, 71.5f, 1.80f, 60, "M", "RAPIDO", false);
        when(repositoryPaciente.saveAndFlush(nuevo)).thenReturn(nuevo);

        //act
        Paciente guardado = service.addPaciente(nuevo);

        //assert
        assertEquals("11111111A", guardado.getDni());
        verify(repositoryPaciente, times(1)).saveAndFlush(nuevo);
    }

    @Test
    @DisplayName("Actualizar paciente existente modifica todos sus parámetros clínicos e historiales")
    public void updatePaciente_PacienteExistente_ActualizaCampos() {
        //arrange
        Paciente existente = new Paciente("11111111A", 70.0f, 71.5f, 1.80f, 60, "M", "RAPIDO", false);
        Paciente cambios = new Paciente("11111111A", 69.5f, 70.0f, 1.80f, 61, "M", "LENTO", true);
        List<Historial> historiales = Arrays.asList(new Historial());
        cambios.setHistoriales(historiales);

        when(repositoryPaciente.getReferenceById("11111111A")).thenReturn(existente);

        //act
        service.updatePaciente(cambios);

        //assert
        assertEquals(69.5f, existente.getPesoSeco());
        assertEquals(70.0f, existente.getPeso());
        assertEquals(1.80f, existente.getAltura());
        assertEquals(61, existente.getEdad());
        assertEquals("LENTO", existente.getRutinaActual());
        assertTrue(existente.isDialisisEnCurso());
        assertEquals(1, existente.getHistoriales().size());
        verify(repositoryPaciente, times(1)).saveAndFlush(existente);
    }

    @Test
    @DisplayName("Actualizar paciente que no existe lanza EntityNotFoundException")
    public void updatePaciente_DniInexistente_LanzaExcepcion() {
        //arrange
        Paciente inexistente = new Paciente();
        inexistente.setDni("99999999Z");
        when(repositoryPaciente.getReferenceById("99999999Z")).thenThrow(EntityNotFoundException.class);

        //act & assert
        assertThrows(EntityNotFoundException.class, () -> service.updatePaciente(inexistente));
        verify(repositoryPaciente, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Eliminar paciente por DNI lo desvincula de máquina, historiales y personal sanitario antes de borrarlo")
    public void removePacienteID_PacienteConRelaciones_DesvinculaYElimina() {
        //arrange
        Paciente paciente = new Paciente("11111111A", 70.0f, 71.5f, 1.80f, 60, "M", "RAPIDO", false);

        MaquinaDialisis maquina = new MaquinaDialisis();
        maquina.setId("MAQ-01");
        maquina.setPaciente(paciente);

        Historial historial = new Historial();
        historial.setPaciente(paciente);
        paciente.setHistoriales(new ArrayList<>(Arrays.asList(historial)));

        PersonalSanitario personal = new PersonalSanitario();
        personal.setId("MED-01");
        personal.setPacientes(new ArrayList<>(Arrays.asList(paciente)));
        paciente.setPersonalSanitario(personal);

        when(repositoryPaciente.findById("11111111A")).thenReturn(Optional.of(paciente));
        when(repositoryMaquinaDialisis.findAll()).thenReturn(Arrays.asList(maquina));
        when(repositoryPersonalSanitario.findAll()).thenReturn(Arrays.asList(personal));

        //act
        service.removePacienteID("11111111A");

        //assert
        assertNull(maquina.getPaciente());
        assertNull(historial.getPaciente());
        assertTrue(paciente.getHistoriales().isEmpty());
        assertTrue(personal.getPacientes().isEmpty());
        assertNull(paciente.getPersonalSanitario());
        verify(repositoryMaquinaDialisis, times(1)).saveAndFlush(maquina);
        verify(repositoryPersonalSanitario, times(1)).saveAndFlush(personal);
        verify(repositoryPaciente, times(1)).saveAndFlush(paciente);
        verify(repositoryPaciente, times(1)).delete(paciente);
    }

    @Test
    @DisplayName("Eliminar paciente por DNI inexistente no ejecuta borrado en base de datos")
    public void removePacienteID_DniInexistente_NoElimina() {
        //arrange
        when(repositoryPaciente.findById("99999999Z")).thenReturn(Optional.empty());

        //act
        service.removePacienteID("99999999Z");

        //assert
        verify(repositoryPaciente, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar paciente pasando null o paciente sin DNI no realiza ninguna operación")
    public void removePaciente_NuloOSinDni_NoHaceNada() {
        //arrange
        Paciente sinDni = new Paciente();

        //act
        service.removePaciente(null);
        service.removePaciente(sinDni);

        //assert
        verify(repositoryPaciente, never()).findById(any());
        verify(repositoryPaciente, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar paciente pasando objeto válido elimina el registro")
    public void removePaciente_ObjetoValido_EliminaCorrectamente() {
        //arrange
        Paciente paciente = new Paciente("11111111A", 70.0f, 71.5f, 1.80f, 60, "M", "RAPIDO", false);
        when(repositoryPaciente.findById("11111111A")).thenReturn(Optional.of(paciente));
        when(repositoryMaquinaDialisis.findAll()).thenReturn(new ArrayList<>());
        when(repositoryPersonalSanitario.findAll()).thenReturn(new ArrayList<>());

        //act
        service.removePaciente(paciente);

        //assert
        assertFalse(paciente.isDialisisEnCurso());
        verify(repositoryPaciente, times(1)).delete(paciente);
    }
    @Test
    @DisplayName("Actualizar paciente con historiales nulos mantiene los parámetros sin sobrescribir la lista")
    public void updatePaciente_HistorialesNulos_ActualizaSinCambiarHistoriales() {
        //arrange
        Paciente existente = new Paciente("11111111A", 70.0f, 71.5f, 1.80f, 60, "M", "RAPIDO", false);
        Paciente cambios = new Paciente("11111111A", 69.0f, 70.0f, 1.80f, 61, "M", "LENTO", true);
        cambios.setHistoriales(null);

        when(repositoryPaciente.getReferenceById("11111111A")).thenReturn(existente);

        //act
        service.updatePaciente(cambios);

        //assert
        assertEquals("LENTO", existente.getRutinaActual());
        assertNull(existente.getHistoriales());
        verify(repositoryPaciente, times(1)).saveAndFlush(existente);
    }

    @Test
    @DisplayName("Eliminar paciente por DNI ignora máquinas sin él o vacías y personal con lista nula u otros pacientes")
    public void removePacienteID_RelacionesDeOtrosPacientes_EliminaCorrectamente() {
        //arrange
        Paciente paciente = new Paciente("11111111A", 70.0f, 71.5f, 1.80f, 60, "M", "RAPIDO", false);
        Paciente otroPaciente = new Paciente("22222222B", 60.0f, 61.0f, 1.65f, 40, "F", "LENTO", false);

        MaquinaDialisis maquinaVacia = new MaquinaDialisis();
        maquinaVacia.setId("MAQ-VACIA");
        maquinaVacia.setPaciente(null);

        MaquinaDialisis maquinaOtro = new MaquinaDialisis();
        maquinaOtro.setId("MAQ-OTRO");
        maquinaOtro.setPaciente(otroPaciente);

        PersonalSanitario personalListaNula = new PersonalSanitario();
        personalListaNula.setId("MED-NULL");
        personalListaNula.setPacientes(null);

        PersonalSanitario personalOtro = new PersonalSanitario();
        personalOtro.setId("MED-OTRO");
        personalOtro.setPacientes(new ArrayList<>(Arrays.asList(otroPaciente)));

        when(repositoryPaciente.findById("11111111A")).thenReturn(Optional.of(paciente));
        when(repositoryMaquinaDialisis.findAll()).thenReturn(Arrays.asList(maquinaVacia, maquinaOtro));
        when(repositoryPersonalSanitario.findAll()).thenReturn(Arrays.asList(personalListaNula, personalOtro));

        //act
        service.removePacienteID("11111111A");

        //assert
        assertEquals(otroPaciente, maquinaOtro.getPaciente());
        assertEquals(1, personalOtro.getPacientes().size());
        verify(repositoryPaciente, times(1)).delete(paciente);
    }
}