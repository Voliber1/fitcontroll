package com.example.fitcontroll.repository;

import com.example.fitcontroll.dao.PersistenciaException;
import com.example.fitcontroll.dao.SocioDAO;
import com.example.fitcontroll.model.EstadoMembresia;
import com.example.fitcontroll.model.Membresia;
import com.example.fitcontroll.model.Socio;
import com.example.fitcontroll.dao.MembresiaDAO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GimnasioRepository {

    private final SocioDAO socioDAO;
    private final MembresiaDAO membresiaDAO;

    private final Map<String, Socio> socios = new LinkedHashMap<>();
    private final List<Membresia> membresias = new ArrayList<>();

    public GimnasioRepository(SocioDAO socioDAO, MembresiaDAO membresiaDAO) {
        this.socioDAO = socioDAO;
        this.membresiaDAO = membresiaDAO;
    }

    public void cargar() throws PersistenciaException {
        List<Socio> sociosLeidos = socioDAO.obtenerTodos();
        List<Membresia> membresiasLeidas = membresiaDAO.obtenerTodas();

        socios.clear();
        for (Socio socio : sociosLeidos) {
            socios.put(socio.getRut(), socio);
        }
        membresias.clear();
        for (Membresia membresia : membresiasLeidas) {
            Socio compartido = socios.putIfAbsent(membresia.getSocio().getRut(), membresia.getSocio());
            if (compartido != null) {
                membresia.setSocio(compartido);
            }
            membresias.add(membresia);
        }
    }

    public List<Membresia> obtenerMembresias() {
        return new ArrayList<>(membresias);
    }

    public List<Socio> obtenerSocios() {
        List<Socio> lista = new ArrayList<>(socios.values());
        lista.sort(Comparator.comparing(Socio::getNombre, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    public boolean existeCodigo(String codigo) {
        return buscarPorCodigo(codigo) != null;
    }

    public boolean existeSocio(String rut) {
        return socios.containsKey(rut);
    }

    public Membresia buscarPorCodigo(String codigo) {
        for (Membresia membresia : membresias) {
            if (membresia.getCodigo().equalsIgnoreCase(codigo)) {
                return membresia;
            }
        }
        return null;
    }

    public int contarPorSocio(Socio socio) {
        int cantidad = 0;
        for (Membresia membresia : membresias) {
            if (membresia.getSocio().equals(socio)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public int contarVigentesPorTipo(String tipo) {
        int cantidad = 0;
        for (Membresia membresia : membresias) {
            if (membresia.getTipo().equals(tipo) && !membresia.getEstado().esUltimo()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public double valorCalculado(Membresia membresia) {
        if (Variantes.R4_DESCUENTO_CANTIDAD
                && contarPorSocio(membresia.getSocio()) >= Variantes.MINIMO_PARA_DESCUENTO) {
            return membresia.calcularCostoTotal(Variantes.DESCUENTO);
        }
        return membresia.calcularCostoTotal();
    }

    public double sumarValores(List<Membresia> lista) {
        double total = 0;
        for (Membresia membresia : lista) {
            total += valorCalculado(membresia);
        }
        return total;
    }

    public List<EstadoMembresia> estadosPermitidos(Membresia actual) {
        if (!Variantes.R1_AVANCE_ESTADO) {
            return Arrays.asList(EstadoMembresia.values());
        }
        List<EstadoMembresia> estados = new ArrayList<>();
        estados.add(actual.getEstado());
        if (!actual.getEstado().esUltimo()) {
            estados.add(actual.getEstado().siguiente());
        }
        return estados;
    }

    public void verificarModificable(Membresia membresia) throws ReglaNegocioException {
        if (Variantes.R1_AVANCE_ESTADO && membresia.getEstado().esUltimo()) {
            throw new ReglaNegocioException("La membresía " + membresia.getCodigo()
                    + " está " + membresia.getEstado() + ": ya no se puede editar ni eliminar.");
        }
    }

    public void registrar(Membresia nueva) throws ReglaNegocioException, PersistenciaException {
        if (existeCodigo(nueva.getCodigo())) {
            throw new ReglaNegocioException("Código: ya existe una membresía " + nueva.getCodigo() + ".");
        }
        if (nueva.getEstado() != EstadoMembresia.inicial()) {
            throw new ReglaNegocioException("Una membresía nueva debe partir en " + EstadoMembresia.inicial() + ".");
        }
        verificarLimitePorSocio(nueva.getSocio(), null);
        verificarCapacidad(nueva.getTipo());

        Socio socio = nueva.getSocio();
        if (!socios.containsKey(socio.getRut())) {
            socioDAO.insertar(socio);
            socios.put(socio.getRut(), socio);
        }
        membresiaDAO.insertar(nueva);
        membresias.add(nueva);
    }

    public void actualizar(Membresia original, Membresia modificada)
            throws ReglaNegocioException, PersistenciaException {
        if (!original.getCodigo().equals(modificada.getCodigo())) {
            throw new ReglaNegocioException("Código: no se puede modificar una vez registrado.");
        }
        verificarModificable(original);
        if (!estadosPermitidos(original).contains(modificada.getEstado())) {
            throw new ReglaNegocioException("Estado: desde " + original.getEstado()
                    + " solo puede pasar a " + original.getEstado().siguiente() + ".");
        }
        if (!original.getSocio().equals(modificada.getSocio())) {
            verificarLimitePorSocio(modificada.getSocio(), original);
        }

        Socio socio = modificada.getSocio();
        if (!socios.containsKey(socio.getRut())) {
            socioDAO.insertar(socio);
            socios.put(socio.getRut(), socio);
        }
        membresiaDAO.actualizar(modificada);
        membresias.set(membresias.indexOf(original), modificada);
    }

    public void eliminar(Membresia membresia) throws ReglaNegocioException, PersistenciaException {
        verificarModificable(membresia);
        membresiaDAO.eliminar(membresia.getCodigo());
        membresias.remove(membresia);
    }

    private void verificarLimitePorSocio(Socio socio, Membresia excluida) throws ReglaNegocioException {
        if (!Variantes.R2_LIMITE_POR_SOCIO) {
            return;
        }
        int cantidad = contarPorSocio(socio);
        if (excluida != null && excluida.getSocio().equals(socio)) {
            cantidad--;
        }
        if (cantidad >= Variantes.LIMITE_POR_SOCIO) {
            throw new ReglaNegocioException("Socio: " + socio.getNombre() + " ya tiene "
                    + cantidad + " membresías (máximo " + Variantes.LIMITE_POR_SOCIO + ").");
        }
    }

    private void verificarCapacidad(String tipo) throws ReglaNegocioException {
        if (!Variantes.R3_CAPACIDAD_POR_TIPO) {
            return;
        }
        int capacidad = Variantes.CAPACIDAD_POR_TIPO.getOrDefault(tipo, Integer.MAX_VALUE);
        if (contarVigentesPorTipo(tipo) >= capacidad) {
            throw new ReglaNegocioException("Tipo: " + tipo + " alcanzó su capacidad de "
                    + capacidad + " membresías vigentes.");
        }
    }
}