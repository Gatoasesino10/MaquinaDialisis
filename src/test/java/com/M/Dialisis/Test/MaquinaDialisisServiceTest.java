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
import com.M.Dialisis.model.MaquinaDialisisService;
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PersonalSanitario;
import com.M.Dialisis.model.RepositoryMaquinaDialisis;
import com.M.Dialisis.model.RepositoryPaciente;
import com.M.Dialisis.model.RepositoryPersonalSanitario;
import com.M.Dialisis.model.RepositoryTecnico;
import com.M.Dialisis.model.Tecnico;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class MaquinaDialisisServiceTest {

    @Mock
    private RepositoryMaquinaDialisis repositoryMaquinaDialisis;

    @Mock
    private RepositoryPaciente repositoryPaciente;

    @Mock
    private RepositoryPersonalSanitario repositoryPersonalSanitario;

    @Mock
    private RepositoryTecnico repositoryTecnico;

    @InjectMocks
    private MaquinaDialisisService service;

    @Test
    @DisplayName("Obtener todas las máquinas devuelve la lista completa del repositorio")
    public void getAllMaquinasDialisis_ExistenRegistros_RetornaLista() {
        //arrange
        MaquinaDialisis m1 = new MaquinaDialisis("MAQ-01", true, true, 90, 36.5f, 300, false, true);
        MaquinaDialisis m2 = new MaquinaDialisis("MAQ-02", false, true, 40, 36.0f, 0, false, false);
        when(repositoryMaquinaDialisis.findAll()).thenReturn(Arrays.asList(m1, m2));

        //act
        List<MaquinaDialisis> resultado = service.getAllMaquinasDialisis();

        //assert
        assertEquals(2, resultado.size());
        verify(repositoryMaquinaDialisis, times(1)).findAll();
    }

    @Test
    @DisplayName("Buscar máquina por ID existente devuelve la máquina esperada")
    public void getMaquinaDialisis_IdExistente_RetornaMaquina() {
        //arrange
        MaquinaDialisis maquina = new MaquinaDialisis("MAQ-01", true, true, 90, 36.5f, 300, false, true);
        when(repositoryMaquinaDialisis.getReferenceById("MAQ-01")).thenReturn(maquina);

        //act
        MaquinaDialisis resultado = service.getMaquinaDialisis("MAQ-01");

        //assert
        assertEquals("MAQ-01", resultado.getId());
        assertEquals(90, resultado.getNivelAgua());
    }

    @Test
    @DisplayName("Añadir una máquina básica la guarda en el repositorio y la retorna")
    public void addMaquinaDialisis_MaquinaValida_GuardaYRetorna() {
        //arrange
        MaquinaDialisis nueva = new MaquinaDialisis("MAQ-01", true, true, 80, 36.5f, 280, false, false);
        when(repositoryMaquinaDialisis.saveAndFlush(nueva)).thenReturn(nueva);

        //act
        MaquinaDialisis guardada = service.addMaquinaDialisis(nueva);

        //assert
        assertEquals("MAQ-01", guardada.getId());
        verify(repositoryMaquinaDialisis, times(1)).saveAndFlush(nueva);
    }

    @Test
    @DisplayName("Añadir máquina con relaciones enlaza paciente, personal y técnico y libera el paciente de otra máquina")
    public void addMaquinaDialisisConRelaciones_RelacionesValidas_AsociaYReasignaOneToOne() {
        //arrange
        Paciente paciente = new Paciente();
        paciente.setDni("12345678A");

        MaquinaDialisis otraMaquina = new MaquinaDialisis();
        otraMaquina.setId("MAQ-ANTIGUA");
        otraMaquina.setPaciente(paciente);

        MaquinaDialisis nueva = new MaquinaDialisis("MAQ-01", true, true, 95, 36.6f, 300, false, true);

        PersonalSanitario personal = new PersonalSanitario();
        personal.setId("MED-01");

        Tecnico tecnico = new Tecnico("TEC-01", "MAQ-01", true, true);

        when(repositoryMaquinaDialisis.saveAndFlush(nueva)).thenReturn(nueva);
        when(repositoryMaquinaDialisis.findAll()).thenReturn(Arrays.asList(otraMaquina, nueva));
        when(repositoryPaciente.findById("12345678A")).thenReturn(Optional.of(paciente));
        when(repositoryPersonalSanitario.findAll()).thenReturn(new ArrayList<>());
        when(repositoryPersonalSanitario.findById("MED-01")).thenReturn(Optional.of(personal));
        when(repositoryTecnico.findAll()).thenReturn(new ArrayList<>());
        when(repositoryTecnico.findById("TEC-01")).thenReturn(Optional.of(tecnico));

        //act
        MaquinaDialisis resultado = service.addMaquinaDialisisConRelaciones(nueva, "12345678A", "MED-01", "TEC-01");

        //assert
        assertNull(otraMaquina.getPaciente());
        assertEquals(paciente, resultado.getPaciente());
        assertEquals(personal, resultado.getPersonalSanitario());
        assertEquals(tecnico, resultado.getTecnico());
        assertTrue(personal.getMaquinas().contains(nueva));
        assertTrue(tecnico.getMaquinas().contains(nueva));
    }

    @Test
    @DisplayName("Actualizar máquina existente modifica sus parámetros e historiales")
    public void updateMaquinaDialisis_MaquinaExistente_ActualizaCampos() {
        //arrange
        MaquinaDialisis existente = new MaquinaDialisis("MAQ-01", false, false, 20, 35.0f, 100, true, false);
        MaquinaDialisis cambios = new MaquinaDialisis("MAQ-01", true, true, 85, 36.8f, 320, false, true);
        List<Historial> historiales = Arrays.asList(new Historial());
        cambios.setHistoriales(historiales);

        when(repositoryMaquinaDialisis.getReferenceById("MAQ-01")).thenReturn(existente);

        //act
        service.updateMaquinaDialisis(cambios);

        //assert
        assertTrue(existente.isEstadoVia());
        assertTrue(existente.isAlimentacionOk());
        assertEquals(85, existente.getNivelAgua());
        assertEquals(36.8f, existente.getTemperatura());
        assertEquals(320, existente.getFlujoSanguineo());
        assertFalse(existente.isAireDetectado());
        assertTrue(existente.isEnFuncionamiento());
        assertEquals(1, existente.getHistoriales().size());
        verify(repositoryMaquinaDialisis, times(1)).saveAndFlush(existente);
    }

    @Test
    @DisplayName("Actualizar máquina que no existe lanza EntityNotFoundException")
    public void updateMaquinaDialisis_IdInexistente_LanzaExcepcion() {
        //arrange
        MaquinaDialisis inexistente = new MaquinaDialisis();
        inexistente.setId("NO-EXISTE");
        when(repositoryMaquinaDialisis.getReferenceById("NO-EXISTE")).thenThrow(EntityNotFoundException.class);

        //act & assert
        assertThrows(EntityNotFoundException.class, () -> service.updateMaquinaDialisis(inexistente));
        verify(repositoryMaquinaDialisis, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Actualizar máquina con relaciones desvincula paciente, personal y técnico si llegan vacíos")
    public void updateMaquinaDialisisConRelaciones_IdsVacios_DesasociaRelaciones() {
        //arrange
        Paciente paciente = new Paciente();
        paciente.setDni("12345678A");

        MaquinaDialisis existente = new MaquinaDialisis("MAQ-01", true, true, 80, 36.5f, 280, false, true);
        existente.setPaciente(paciente);

        PersonalSanitario personal = new PersonalSanitario();
        personal.setId("MED-01");
        personal.setMaquinas(new ArrayList<>(Arrays.asList(existente)));
        existente.setPersonalSanitario(personal);

        Tecnico tecnico = new Tecnico("TEC-01", "MAQ-01", true, true);
        tecnico.setMaquinas(new ArrayList<>(Arrays.asList(existente)));
        existente.setTecnico(tecnico);

        MaquinaDialisis cambios = new MaquinaDialisis("MAQ-01", true, true, 75, 36.5f, 250, false, false);

        when(repositoryMaquinaDialisis.findById("MAQ-01")).thenReturn(Optional.of(existente));
        when(repositoryPersonalSanitario.findAll()).thenReturn(Arrays.asList(personal));
        when(repositoryTecnico.findAll()).thenReturn(Arrays.asList(tecnico));

        //act
        service.updateMaquinaDialisisConRelaciones(cambios, "", "", "");

        //assert
        assertNull(existente.getPaciente());
        assertNull(existente.getPersonalSanitario());
        assertNull(existente.getTecnico());
        assertTrue(personal.getMaquinas().isEmpty());
        assertTrue(tecnico.getMaquinas().isEmpty());
    }

    @Test
    @DisplayName("Actualizar máquina con relaciones no hace nada si el ID de la máquina no existe")
    public void updateMaquinaDialisisConRelaciones_IdInexistente_NoGuardaCambios() {
        //arrange
        MaquinaDialisis inexistente = new MaquinaDialisis();
        inexistente.setId("NO-EXISTE");
        when(repositoryMaquinaDialisis.findById("NO-EXISTE")).thenReturn(Optional.empty());

        //act
        service.updateMaquinaDialisisConRelaciones(inexistente, "12345678A", "MED-01", "TEC-01");

        //assert
        verify(repositoryMaquinaDialisis, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Eliminar máquina por ID limpia sus historiales, desvincula personal y técnico y elimina la máquina")
    public void removeMaquinaDialisisID_MaquinaConRelaciones_DesvinculaYElimina() {
        //arrange
        MaquinaDialisis maquina = new MaquinaDialisis("MAQ-01", true, true, 80, 36.5f, 280, false, false);
        Historial historial = new Historial();
        historial.setMaquinaDialisis(maquina);
        maquina.setHistoriales(new ArrayList<>(Arrays.asList(historial)));

        PersonalSanitario personal = new PersonalSanitario();
        personal.setId("MED-01");
        personal.setMaquinas(new ArrayList<>(Arrays.asList(maquina)));

        Tecnico tecnico = new Tecnico("TEC-01", "MAQ-01", true, true);
        tecnico.setMaquinas(new ArrayList<>(Arrays.asList(maquina)));

        when(repositoryMaquinaDialisis.findById("MAQ-01")).thenReturn(Optional.of(maquina));
        when(repositoryPersonalSanitario.findAll()).thenReturn(Arrays.asList(personal));
        when(repositoryTecnico.findAll()).thenReturn(Arrays.asList(tecnico));

        //act
        service.removeMaquinaDialisisID("MAQ-01");

        //assert
        assertNull(historial.getMaquinaDialisis());
        assertTrue(maquina.getHistoriales().isEmpty());
        assertTrue(personal.getMaquinas().isEmpty());
        assertTrue(tecnico.getMaquinas().isEmpty());
        assertNull(maquina.getPaciente());
        assertNull(maquina.getPersonalSanitario());
        assertNull(maquina.getTecnico());
        verify(repositoryMaquinaDialisis, times(1)).delete(maquina);
    }

    @Test
    @DisplayName("Eliminar máquina por ID inexistente no ejecuta borrado en base de datos")
    public void removeMaquinaDialisisID_IdInexistente_NoElimina() {
        //arrange
        when(repositoryMaquinaDialisis.findById("NO-EXISTE")).thenReturn(Optional.empty());

        //act
        service.removeMaquinaDialisisID("NO-EXISTE");

        //assert
        verify(repositoryMaquinaDialisis, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar máquina pasando null o máquina sin ID no realiza ninguna operación")
    public void removeMaquinaDialisis_NuloOSinId_NoHaceNada() {
        //arrange
        MaquinaDialisis sinId = new MaquinaDialisis();

        //act
        service.removeMaquinaDialisis(null);
        service.removeMaquinaDialisis(sinId);

        //assert
        verify(repositoryMaquinaDialisis, never()).findById(any());
        verify(repositoryMaquinaDialisis, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar máquina pasando objeto válido elimina el registro")
    public void removeMaquinaDialisis_ObjetoValido_EliminaCorrectamente() {
        //arrange
        MaquinaDialisis maquina = new MaquinaDialisis("MAQ-01", true, true, 80, 36.5f, 280, false, false);
        when(repositoryMaquinaDialisis.findById("MAQ-01")).thenReturn(Optional.of(maquina));
        when(repositoryPersonalSanitario.findAll()).thenReturn(new ArrayList<>());
        when(repositoryTecnico.findAll()).thenReturn(new ArrayList<>());

        //act
        service.removeMaquinaDialisis(maquina);

        //assert
        verify(repositoryMaquinaDialisis, times(1)).delete(maquina);
    }

    @Test
    @DisplayName("Actualizar máquina con historiales nulos mantiene los parámetros sin sobrescribir la lista")
    public void updateMaquinaDialisis_HistorialesNulos_ActualizaSinCambiarHistoriales() {
        //arrange
        MaquinaDialisis existente = new MaquinaDialisis("MAQ-01", false, false, 20, 35.0f, 100, true, false);
        MaquinaDialisis cambios = new MaquinaDialisis("MAQ-01", true, true, 80, 36.5f, 300, false, true);
        cambios.setHistoriales(null);

        when(repositoryMaquinaDialisis.getReferenceById("MAQ-01")).thenReturn(existente);

        //act
        service.updateMaquinaDialisis(cambios);

        //assert
        assertTrue(existente.isEstadoVia());
        assertNull(existente.getHistoriales());
        verify(repositoryMaquinaDialisis, times(1)).saveAndFlush(existente);
    }

    @Test
    @DisplayName("Añadir máquina con relaciones nulas no consulta ni modifica repositorios de relaciones")
    public void addMaquinaDialisisConRelaciones_ParametrosNulos_NoAsociaRelaciones() {
        //arrange
        MaquinaDialisis nueva = new MaquinaDialisis("MAQ-01", true, true, 90, 36.5f, 300, false, false);
        when(repositoryMaquinaDialisis.saveAndFlush(nueva)).thenReturn(nueva);

        //act
        MaquinaDialisis resultado = service.addMaquinaDialisisConRelaciones(nueva, null, null, null);

        //assert
        assertNull(resultado.getPaciente());
        assertNull(resultado.getPersonalSanitario());
        assertNull(resultado.getTecnico());
        verify(repositoryPaciente, never()).findById(any());
        verify(repositoryPersonalSanitario, never()).findById(any());
        verify(repositoryTecnico, never()).findById(any());
    }

    @Test
    @DisplayName("Asociar relaciones cubre otras máquinas sin paciente o con otro DNI y personal/técnico inexistentes")
    public void addMaquinaDialisisConRelaciones_PersonalYTecnicoInexistentes_CubreRamasFaltantes() {
        //arrange
        MaquinaDialisis nueva = new MaquinaDialisis("MAQ-01", true, true, 90, 36.5f, 300, false, false);

        MaquinaDialisis sinPaciente = new MaquinaDialisis();
        sinPaciente.setId("MAQ-02");
        sinPaciente.setPaciente(null);

        Paciente otroPaciente = new Paciente();
        otroPaciente.setDni("99999999Z");
        MaquinaDialisis conOtroPaciente = new MaquinaDialisis();
        conOtroPaciente.setId("MAQ-03");
        conOtroPaciente.setPaciente(otroPaciente);

        PersonalSanitario personalListaNula = new PersonalSanitario();
        personalListaNula.setId("MED-NULL");
        personalListaNula.setMaquinas(null);

        PersonalSanitario personalOtraMaquina = new PersonalSanitario();
        personalOtraMaquina.setId("MED-OTRA");
        personalOtraMaquina.setMaquinas(new ArrayList<>(Arrays.asList(sinPaciente)));

        Tecnico tecnicoListaNula = new Tecnico("TEC-NULL", "MAQ-02", true, true);
        tecnicoListaNula.setMaquinas(null);

        Tecnico tecnicoOtraMaquina = new Tecnico("TEC-OTRA", "MAQ-02", true, true);
        tecnicoOtraMaquina.setMaquinas(new ArrayList<>(Arrays.asList(sinPaciente)));

        when(repositoryMaquinaDialisis.saveAndFlush(nueva)).thenReturn(nueva);
        when(repositoryMaquinaDialisis.findAll()).thenReturn(Arrays.asList(nueva, sinPaciente, conOtroPaciente));
        when(repositoryPaciente.findById("12345678A")).thenReturn(Optional.empty());
        when(repositoryPersonalSanitario.findAll()).thenReturn(Arrays.asList(personalListaNula, personalOtraMaquina));
        when(repositoryPersonalSanitario.findById("MED-NO")).thenReturn(Optional.empty());
        when(repositoryTecnico.findAll()).thenReturn(Arrays.asList(tecnicoListaNula, tecnicoOtraMaquina));
        when(repositoryTecnico.findById("TEC-NO")).thenReturn(Optional.empty());

        //act
        MaquinaDialisis resultado = service.addMaquinaDialisisConRelaciones(nueva, "12345678A", "MED-NO", "TEC-NO");

        //assert
        assertNull(resultado.getPaciente());
        assertNull(resultado.getPersonalSanitario());
        assertNull(resultado.getTecnico());
        assertEquals(otroPaciente, conOtroPaciente.getPaciente());
    }

    @Test
    @DisplayName("Añadir máquina con personal y técnico que ya tienen lista de máquinas la agrega a la lista existente")
    public void addMaquinaDialisisConRelaciones_ListasYaCreadas_AgregaSinCrearNuevaLista() {
        //arrange
        MaquinaDialisis nueva = new MaquinaDialisis("MAQ-01", true, true, 90, 36.5f, 300, false, false);
        MaquinaDialisis previa = new MaquinaDialisis();
        previa.setId("MAQ-PREVIA");

        PersonalSanitario personal = new PersonalSanitario();
        personal.setId("MED-01");
        personal.setMaquinas(new ArrayList<>(Arrays.asList(previa)));

        Tecnico tecnico = new Tecnico("TEC-01", "MAQ-PREVIA", true, true);
        tecnico.setMaquinas(new ArrayList<>(Arrays.asList(previa)));

        when(repositoryMaquinaDialisis.saveAndFlush(nueva)).thenReturn(nueva);
        when(repositoryPersonalSanitario.findAll()).thenReturn(new ArrayList<>());
        when(repositoryPersonalSanitario.findById("MED-01")).thenReturn(Optional.of(personal));
        when(repositoryTecnico.findAll()).thenReturn(new ArrayList<>());
        when(repositoryTecnico.findById("TEC-01")).thenReturn(Optional.of(tecnico));

        //act
        MaquinaDialisis resultado = service.addMaquinaDialisisConRelaciones(nueva, null, "MED-01", "TEC-01");

        //assert
        assertEquals(personal, resultado.getPersonalSanitario());
        assertEquals(tecnico, resultado.getTecnico());
        assertEquals(2, personal.getMaquinas().size());
        assertEquals(2, tecnico.getMaquinas().size());
    }

    @Test
    @DisplayName("Eliminar máquina por ID ignora personal y técnicos con lista nula o que no tienen esa máquina")
    public void removeMaquinaDialisisID_PersonalYTecnicoSinEsaMaquina_EliminaCorrectamente() {
        //arrange
        MaquinaDialisis maquina = new MaquinaDialisis("MAQ-01", true, true, 80, 36.5f, 280, false, false);
        MaquinaDialisis otra = new MaquinaDialisis();
        otra.setId("MAQ-OTRA");

        PersonalSanitario personalListaNula = new PersonalSanitario();
        personalListaNula.setId("MED-NULL");
        personalListaNula.setMaquinas(null);

        PersonalSanitario personalOtra = new PersonalSanitario();
        personalOtra.setId("MED-OTRA");
        personalOtra.setMaquinas(new ArrayList<>(Arrays.asList(otra)));

        Tecnico tecnicoListaNula = new Tecnico("TEC-NULL", "MAQ-OTRA", true, true);
        tecnicoListaNula.setMaquinas(null);

        Tecnico tecnicoOtra = new Tecnico("TEC-OTRA", "MAQ-OTRA", true, true);
        tecnicoOtra.setMaquinas(new ArrayList<>(Arrays.asList(otra)));

        when(repositoryMaquinaDialisis.findById("MAQ-01")).thenReturn(Optional.of(maquina));
        when(repositoryPersonalSanitario.findAll()).thenReturn(Arrays.asList(personalListaNula, personalOtra));
        when(repositoryTecnico.findAll()).thenReturn(Arrays.asList(tecnicoListaNula, tecnicoOtra));

        //act
        service.removeMaquinaDialisisID("MAQ-01");

        //assert
        assertEquals(1, personalOtra.getMaquinas().size());
        assertEquals(1, tecnicoOtra.getMaquinas().size());
        verify(repositoryMaquinaDialisis, times(1)).delete(maquina);
    }
}