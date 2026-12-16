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
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PersonalSanitario;
import com.M.Dialisis.model.PersonalSanitarioService;
import com.M.Dialisis.model.RepositoryPersonalSanitario;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class PersonalSanitarioServiceTest {

    @Mock
    private RepositoryPersonalSanitario repositoryPersonalSanitario;

    @InjectMocks
    private PersonalSanitarioService service;

    @Test
    @DisplayName("Obtener todo el personal sanitario devuelve la lista completa del repositorio")
    public void getAllPersonalSanitario_ExistenRegistros_RetornaLista() {
        //arrange
        PersonalSanitario p1 = new PersonalSanitario("MED-01", 36.5f, false, true, false);
        PersonalSanitario p2 = new PersonalSanitario("MED-02", 37.8f, true, false, true);
        when(repositoryPersonalSanitario.findAll()).thenReturn(Arrays.asList(p1, p2));

        //act
        List<PersonalSanitario> resultado = service.getAllPersonalSanitario();

        //assert
        assertEquals(2, resultado.size());
        verify(repositoryPersonalSanitario, times(1)).findAll();
    }

    @Test
    @DisplayName("Buscar personal sanitario por ID existente devuelve el registro esperado")
    public void getPersonalSanitario_IdExistente_RetornaPersonal() {
        //arrange
        PersonalSanitario personal = new PersonalSanitario("MED-01", 36.5f, false, true, false);
        when(repositoryPersonalSanitario.getReferenceById("MED-01")).thenReturn(personal);

        //act
        PersonalSanitario resultado = service.getPersonalSanitario("MED-01");

        //assert
        assertEquals("MED-01", resultado.getId());
        assertEquals(36.5f, resultado.getUltimaTemperatura());
    }

    @Test
    @DisplayName("Añadir un miembro del personal sanitario válido lo guarda y lo retorna")
    public void addPersonalSanitario_PersonalValido_GuardaYRetorna() {
        //arrange
        PersonalSanitario nuevo = new PersonalSanitario("MED-01", 36.5f, false, true, false);
        when(repositoryPersonalSanitario.saveAndFlush(nuevo)).thenReturn(nuevo);

        //act
        PersonalSanitario guardado = service.addPersonalSanitario(nuevo);

        //assert
        assertEquals("MED-01", guardado.getId());
        verify(repositoryPersonalSanitario, times(1)).saveAndFlush(nuevo);
    }

    @Test
    @DisplayName("Actualizar personal sanitario existente modifica sus estados y guarda los cambios")
    public void updatePersonalSanitario_PersonalExistente_ActualizaCampos() {
        //arrange
        PersonalSanitario existente = new PersonalSanitario("MED-01", 36.5f, false, true, false);
        PersonalSanitario cambios = new PersonalSanitario("MED-01", 38.2f, true, false, true);
        when(repositoryPersonalSanitario.getReferenceById("MED-01")).thenReturn(existente);

        //act
        service.updatePersonalSanitario(cambios);

        //assert
        assertEquals(38.2f, existente.getUltimaTemperatura());
        assertTrue(existente.isAireDetectado());
        assertFalse(existente.isDialisisActiva());
        assertTrue(existente.isAmbulanciaEnCamino());
        verify(repositoryPersonalSanitario, times(1)).saveAndFlush(existente);
    }

    @Test
    @DisplayName("Actualizar personal sanitario que no existe lanza EntityNotFoundException")
    public void updatePersonalSanitario_IdInexistente_LanzaExcepcion() {
        //arrange
        PersonalSanitario inexistente = new PersonalSanitario("NO-EXISTE", 36.5f, false, false, false);
        when(repositoryPersonalSanitario.getReferenceById("NO-EXISTE")).thenThrow(EntityNotFoundException.class);

        //act & assert
        assertThrows(EntityNotFoundException.class, () -> service.updatePersonalSanitario(inexistente));
        verify(repositoryPersonalSanitario, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Eliminar personal sanitario por ID desvincula sus pacientes y máquinas antes de borrarlo")
    public void removePersonalSanitarioID_PersonalConRelaciones_DesvinculaYElimina() {
        //arrange
        PersonalSanitario personal = new PersonalSanitario("MED-01", 36.5f, false, true, false);

        Paciente paciente = new Paciente();
        paciente.setDni("12345678A");
        paciente.setPersonalSanitario(personal);
        personal.setPacientes(new ArrayList<>(Arrays.asList(paciente)));

        MaquinaDialisis maquina = new MaquinaDialisis();
        maquina.setId("MAQ-01");
        maquina.setPersonalSanitario(personal);
        personal.setMaquinas(new ArrayList<>(Arrays.asList(maquina)));

        when(repositoryPersonalSanitario.findById("MED-01")).thenReturn(Optional.of(personal));

        //act
        service.removePersonalSanitarioID("MED-01");

        //assert
        assertNull(paciente.getPersonalSanitario());
        assertTrue(personal.getPacientes().isEmpty());
        assertNull(maquina.getPersonalSanitario());
        assertTrue(personal.getMaquinas().isEmpty());
        verify(repositoryPersonalSanitario, times(1)).saveAndFlush(personal);
        verify(repositoryPersonalSanitario, times(1)).delete(personal);
    }

    @Test
    @DisplayName("Eliminar personal sanitario por ID inexistente no ejecuta borrado en base de datos")
    public void removePersonalSanitarioID_IdInexistente_NoElimina() {
        //arrange
        when(repositoryPersonalSanitario.findById("NO-EXISTE")).thenReturn(Optional.empty());

        //act
        service.removePersonalSanitarioID("NO-EXISTE");

        //assert
        verify(repositoryPersonalSanitario, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar personal sanitario pasando null o sin ID no realiza ninguna operación")
    public void removePersonalSanitario_NuloOSinId_NoHaceNada() {
        //arrange
        PersonalSanitario sinId = new PersonalSanitario();

        //act
        service.removePersonalSanitario(null);
        service.removePersonalSanitario(sinId);

        //assert
        verify(repositoryPersonalSanitario, never()).findById(any());
        verify(repositoryPersonalSanitario, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar personal sanitario pasando objeto válido elimina el registro")
    public void removePersonalSanitario_ObjetoValido_EliminaCorrectamente() {
        //arrange
        PersonalSanitario personal = new PersonalSanitario("MED-01", 36.5f, false, true, false);
        when(repositoryPersonalSanitario.findById("MED-01")).thenReturn(Optional.of(personal));

        //act
        service.removePersonalSanitario(personal);

        //assert
        verify(repositoryPersonalSanitario, times(1)).delete(personal);
    }
}