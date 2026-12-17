package com.M.Dialisis.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import com.M.Dialisis.model.HistorialService;
import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.RepositoryHistorial;
import com.M.Dialisis.model.RepositoryMaquinaDialisis;
import com.M.Dialisis.model.RepositoryPaciente;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class HistorialServiceTest {

    @Mock
    private RepositoryHistorial historialRepository;

    @Mock
    private RepositoryMaquinaDialisis maquinaDialisisRepository;

    @Mock
    private RepositoryPaciente pacienteRepository;

    @InjectMocks
    private HistorialService service;

    @Test
    @DisplayName("Obtener todos los historiales devuelve la lista completa del repositorio")
    public void getAllHistoriales_ExistenRegistros_RetornaLista() {
        //arrange
        Historial h1 = new Historial("2026-12-10", 240, "PRU: 70%", "NINGUNO");
        Historial h2 = new Historial("2026-12-12", 210, "PRU: 65%", "TECNICO");
        when(historialRepository.findAll()).thenReturn(Arrays.asList(h1, h2));

        //act
        List<Historial> resultado = service.getAllHistoriales();

        //assert
        assertEquals(2, resultado.size());
        verify(historialRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Buscar historial por ID existente devuelve el informe esperado")
    public void getHistorial_IdExistente_RetornaHistorial() {
        //arrange
        Historial historial = new Historial("2026-12-10", 240, "PRU: 70%", "NINGUNO");
        historial.setIdSesion(1L);
        when(historialRepository.findById(1L)).thenReturn(Optional.of(historial));

        //act
        Historial resultado = service.getHistorial(1L);

        //assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdSesion());
    }

    @Test
    @DisplayName("Buscar historial por ID inexistente devuelve null")
    public void getHistorial_IdInexistente_RetornaNull() {
        //arrange
        when(historialRepository.findById(99L)).thenReturn(Optional.empty());

        //act
        Historial resultado = service.getHistorial(99L);

        //assert
        assertNull(resultado);
    }

    @Test
    @DisplayName("Añadir un historial básico lo guarda y lo retorna")
    public void addHistorial_HistorialValido_GuardaYRetorna() {
        //arrange
        Historial nuevo = new Historial("2026-12-14", 240, "PRU: 71%", "NINGUNO");
        when(historialRepository.saveAndFlush(nuevo)).thenReturn(nuevo);

        //act
        Historial guardado = service.addHistorial(nuevo);

        //assert
        assertEquals("2026-12-14", guardado.getFecha());
        verify(historialRepository, times(1)).saveAndFlush(nuevo);
    }

    @Test
    @DisplayName("Añadir historial con relaciones enlaza correctamente el paciente y la máquina")
    public void addHistorialConRelaciones_DniYMaquinaValidos_AsociaAmbasEntidades() {
        //arrange
        Historial nuevo = new Historial("2026-12-14", 240, "PRU: 71%", "NINGUNO");
        nuevo.setIdSesion(1L);

        Paciente paciente = new Paciente();
        paciente.setDni("12345678A");

        MaquinaDialisis maquina = new MaquinaDialisis();
        maquina.setId("MAQ-01");

        when(historialRepository.saveAndFlush(nuevo)).thenReturn(nuevo);
        when(pacienteRepository.findAll()).thenReturn(new ArrayList<>());
        when(pacienteRepository.findById("12345678A")).thenReturn(Optional.of(paciente));
        when(maquinaDialisisRepository.findAll()).thenReturn(new ArrayList<>());
        when(maquinaDialisisRepository.findById("MAQ-01")).thenReturn(Optional.of(maquina));

        //act
        Historial resultado = service.addHistorialConRelaciones(nuevo, "12345678A", "MAQ-01");

        //assert
        assertEquals(paciente, resultado.getPaciente());
        assertEquals(maquina, resultado.getMaquinaDialisis());
        assertTrue(paciente.getHistoriales().contains(nuevo));
        assertTrue(maquina.getHistoriales().contains(nuevo));
        verify(pacienteRepository, times(1)).saveAndFlush(paciente);
        verify(maquinaDialisisRepository, times(1)).saveAndFlush(maquina);
    }

    @Test
    @DisplayName("Actualizar historial existente modifica sus campos y relaciones")
    public void updateHistorial_HistorialExistente_ActualizaCampos() {
        //arrange
        Historial existente = new Historial("2026-12-10", 200, "PRU: 60%", "NINGUNO");
        existente.setIdSesion(1L);

        Paciente nuevoPaciente = new Paciente();
        nuevoPaciente.setDni("87654321B");
        MaquinaDialisis nuevaMaquina = new MaquinaDialisis();
        nuevaMaquina.setId("MAQ-02");

        Historial cambios = new Historial("2026-12-14", 240, "PRU: 75%", "MEDICO");
        cambios.setIdSesion(1L);
        cambios.setPaciente(nuevoPaciente);
        cambios.setMaquinaDialisis(nuevaMaquina);

        when(historialRepository.getReferenceById(1L)).thenReturn(existente);
        when(historialRepository.saveAndFlush(existente)).thenReturn(existente);

        //act
        Historial resultado = service.updateHistorial(cambios);

        //assert
        assertEquals("2026-12-14", resultado.getFecha());
        assertEquals(240, resultado.getDuracion());
        assertEquals("MEDICO", resultado.getResponsableInterrupcion());
        assertEquals(nuevoPaciente, resultado.getPaciente());
        assertEquals(nuevaMaquina, resultado.getMaquinaDialisis());
    }

    @Test
    @DisplayName("Actualizar historial que no existe lanza EntityNotFoundException")
    public void updateHistorial_IdInexistente_LanzaExcepcion() {
        //arrange
        Historial inexistente = new Historial("2026-12-14", 240, "PRU: 75%", "NINGUNO");
        inexistente.setIdSesion(99L);
        when(historialRepository.getReferenceById(99L)).thenThrow(EntityNotFoundException.class);

        //act & assert
        assertThrows(EntityNotFoundException.class, () -> service.updateHistorial(inexistente));
        verify(historialRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Actualizar historial con relaciones permite desasociar paciente y máquina si llegan vacíos")
    public void updateHistorialConRelaciones_IdsVacios_DesasociaRelaciones() {
        //arrange
        Historial existente = new Historial("2026-12-10", 200, "PRU: 60%", "NINGUNO");
        existente.setIdSesion(1L);

        Paciente pacientePrevio = new Paciente();
        pacientePrevio.setDni("12345678A");
        pacientePrevio.setHistoriales(new ArrayList<>(Arrays.asList(existente)));
        existente.setPaciente(pacientePrevio);

        MaquinaDialisis maquinaPrevia = new MaquinaDialisis();
        maquinaPrevia.setId("MAQ-01");
        maquinaPrevia.setHistoriales(new ArrayList<>(Arrays.asList(existente)));
        existente.setMaquinaDialisis(maquinaPrevia);

        Historial actualizado = new Historial("2026-12-14", 220, "PRU: 69%", "TECNICO");
        actualizado.setIdSesion(1L);

        when(historialRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(pacienteRepository.findAll()).thenReturn(Arrays.asList(pacientePrevio));
        when(maquinaDialisisRepository.findAll()).thenReturn(Arrays.asList(maquinaPrevia));

        //act
        service.updateHistorialConRelaciones(actualizado, "", "");

        //assert
        assertNull(existente.getPaciente());
        assertNull(existente.getMaquinaDialisis());
        assertTrue(pacientePrevio.getHistoriales().isEmpty());
        assertTrue(maquinaPrevia.getHistoriales().isEmpty());
    }

    @Test
    @DisplayName("Actualizar historial con relaciones no hace nada si el ID no existe")
    public void updateHistorialConRelaciones_IdInexistente_NoGuardaCambios() {
        //arrange
        Historial inexistente = new Historial("2026-12-14", 220, "PRU: 69%", "NINGUNO");
        inexistente.setIdSesion(99L);
        when(historialRepository.findById(99L)).thenReturn(Optional.empty());

        //act
        service.updateHistorialConRelaciones(inexistente, "12345678A", "MAQ-01");

        //assert
        verify(historialRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Eliminar historial por ID lo desvincula de su paciente y máquina antes de borrarlo")
    public void removeHistorialID_IdExistenteConRelaciones_DesvinculaYElimina() {
        //arrange
        Historial historial = new Historial("2026-12-10", 240, "PRU: 70%", "NINGUNO");
        historial.setIdSesion(1L);

        Paciente paciente = new Paciente();
        paciente.setHistoriales(new ArrayList<>(Arrays.asList(historial)));

        MaquinaDialisis maquina = new MaquinaDialisis();
        maquina.setHistoriales(new ArrayList<>(Arrays.asList(historial)));

        when(historialRepository.findById(1L)).thenReturn(Optional.of(historial));
        when(maquinaDialisisRepository.findAll()).thenReturn(Arrays.asList(maquina));
        when(pacienteRepository.findAll()).thenReturn(Arrays.asList(paciente));

        //act
        service.removeHistorialID(1L);

        //assert
        assertTrue(paciente.getHistoriales().isEmpty());
        assertTrue(maquina.getHistoriales().isEmpty());
        verify(historialRepository, times(1)).delete(historial);
        verify(historialRepository, times(1)).flush();
    }

    @Test
    @DisplayName("Eliminar historial por ID inexistente no ejecuta ningún borrado")
    public void removeHistorialID_IdInexistente_NoElimina() {
        //arrange
        when(historialRepository.findById(99L)).thenReturn(Optional.empty());

        //act
        service.removeHistorialID(99L);

        //assert
        verify(historialRepository, never()).delete(any());
    }
    @Test
    @DisplayName("Actualizar historial sin paciente ni máquina mantiene nulas o previas esas relaciones")
    public void updateHistorial_SinRelaciones_NoSobrescribePacienteNiMaquina() {
        //arrange
        Historial existente = new Historial("2026-12-10", 200, "PRU: 60%", "NINGUNO");
        existente.setIdSesion(1L);

        Historial cambios = new Historial("2026-12-14", 240, "PRU: 75%", "NINGUNO");
        cambios.setIdSesion(1L);
        cambios.setPaciente(null);
        cambios.setMaquinaDialisis(null);

        when(historialRepository.getReferenceById(1L)).thenReturn(existente);
        when(historialRepository.saveAndFlush(existente)).thenReturn(existente);

        //act
        Historial resultado = service.updateHistorial(cambios);

        //assert
        assertNull(resultado.getPaciente());
        assertNull(resultado.getMaquinaDialisis());
        verify(historialRepository, times(1)).saveAndFlush(existente);
    }

    @Test
    @DisplayName("Añadir historial con relaciones nulas no consulta repositorios de paciente ni máquina")
    public void addHistorialConRelaciones_ParametrosNulos_NoAsociaRelaciones() {
        //arrange
        Historial nuevo = new Historial("2026-12-14", 240, "PRU: 71%", "NINGUNO");
        nuevo.setIdSesion(1L);
        when(historialRepository.saveAndFlush(nuevo)).thenReturn(nuevo);

        //act
        Historial resultado = service.addHistorialConRelaciones(nuevo, null, null);

        //assert
        assertNull(resultado.getPaciente());
        assertNull(resultado.getMaquinaDialisis());
        verify(pacienteRepository, never()).findById(any());
        verify(maquinaDialisisRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Asociar relaciones cubre listas nulas, otros historiales y paciente/máquina inexistentes")
    public void addHistorialConRelaciones_EntidadesInexistentesYListasNulas_CubreRamasFaltantes() {
        //arrange
        Historial nuevo = new Historial("2026-12-14", 240, "PRU: 71%", "NINGUNO");
        nuevo.setIdSesion(1L);

        Historial otroHistorial = new Historial();
        otroHistorial.setIdSesion(99L);

        Paciente pacienteListaNula = new Paciente();
        pacienteListaNula.setDni("P-NULL");
        pacienteListaNula.setHistoriales(null);

        Paciente pacienteOtroHistorial = new Paciente();
        pacienteOtroHistorial.setDni("P-OTRO");
        pacienteOtroHistorial.setHistoriales(new ArrayList<>(Arrays.asList(otroHistorial)));

        MaquinaDialisis maquinaListaNula = new MaquinaDialisis();
        maquinaListaNula.setId("M-NULL");
        maquinaListaNula.setHistoriales(null);

        MaquinaDialisis maquinaOtroHistorial = new MaquinaDialisis();
        maquinaOtroHistorial.setId("M-OTRO");
        maquinaOtroHistorial.setHistoriales(new ArrayList<>(Arrays.asList(otroHistorial)));

        when(historialRepository.saveAndFlush(nuevo)).thenReturn(nuevo);
        when(pacienteRepository.findAll()).thenReturn(Arrays.asList(pacienteListaNula, pacienteOtroHistorial));
        when(pacienteRepository.findById("P-NO")).thenReturn(Optional.empty());
        when(maquinaDialisisRepository.findAll()).thenReturn(Arrays.asList(maquinaListaNula, maquinaOtroHistorial));
        when(maquinaDialisisRepository.findById("M-NO")).thenReturn(Optional.empty());

        //act
        Historial resultado = service.addHistorialConRelaciones(nuevo, "P-NO", "M-NO");

        //assert
        assertNull(resultado.getPaciente());
        assertNull(resultado.getMaquinaDialisis());
        assertEquals(1, pacienteOtroHistorial.getHistoriales().size());
        assertEquals(1, maquinaOtroHistorial.getHistoriales().size());
    }

    @Test
    @DisplayName("Añadir historial con paciente y máquina que ya tienen lista la añade a la existente")
    public void addHistorialConRelaciones_ListasYaCreadas_AgregaSinCrearNuevaLista() {
        //arrange
        Historial nuevo = new Historial("2026-12-14", 240, "PRU: 71%", "NINGUNO");
        nuevo.setIdSesion(1L);

        Historial previo = new Historial();
        previo.setIdSesion(2L);

        Paciente paciente = new Paciente();
        paciente.setDni("12345678A");
        paciente.setHistoriales(new ArrayList<>(Arrays.asList(previo)));

        MaquinaDialisis maquina = new MaquinaDialisis();
        maquina.setId("MAQ-01");
        maquina.setHistoriales(new ArrayList<>(Arrays.asList(previo)));

        when(historialRepository.saveAndFlush(nuevo)).thenReturn(nuevo);
        when(pacienteRepository.findAll()).thenReturn(new ArrayList<>());
        when(pacienteRepository.findById("12345678A")).thenReturn(Optional.of(paciente));
        when(maquinaDialisisRepository.findAll()).thenReturn(new ArrayList<>());
        when(maquinaDialisisRepository.findById("MAQ-01")).thenReturn(Optional.of(maquina));

        //act
        Historial resultado = service.addHistorialConRelaciones(nuevo, "12345678A", "MAQ-01");

        //assert
        assertEquals(paciente, resultado.getPaciente());
        assertEquals(maquina, resultado.getMaquinaDialisis());
        assertEquals(2, paciente.getHistoriales().size());
        assertEquals(2, maquina.getHistoriales().size());
    }

    @Test
    @DisplayName("Eliminar historial por ID ignora pacientes y máquinas con lista nula o con otro historial")
    public void removeHistorialID_EntidadesSinEseHistorial_EliminaCorrectamente() {
        //arrange
        Historial historial = new Historial("2026-12-10", 240, "PRU: 70%", "NINGUNO");
        historial.setIdSesion(1L);

        Historial otro = new Historial();
        otro.setIdSesion(99L);

        Paciente pacienteListaNula = new Paciente();
        pacienteListaNula.setHistoriales(null);

        Paciente pacienteOtro = new Paciente();
        pacienteOtro.setHistoriales(new ArrayList<>(Arrays.asList(otro)));

        MaquinaDialisis maquinaListaNula = new MaquinaDialisis();
        maquinaListaNula.setHistoriales(null);

        MaquinaDialisis maquinaOtro = new MaquinaDialisis();
        maquinaOtro.setHistoriales(new ArrayList<>(Arrays.asList(otro)));

        when(historialRepository.findById(1L)).thenReturn(Optional.of(historial));
        when(maquinaDialisisRepository.findAll()).thenReturn(Arrays.asList(maquinaListaNula, maquinaOtro));
        when(pacienteRepository.findAll()).thenReturn(Arrays.asList(pacienteListaNula, pacienteOtro));

        //act
        service.removeHistorialID(1L);

        //assert
        assertEquals(1, pacienteOtro.getHistoriales().size());
        assertEquals(1, maquinaOtro.getHistoriales().size());
        verify(historialRepository, times(1)).delete(historial);
        verify(historialRepository, times(1)).flush();
    }
}