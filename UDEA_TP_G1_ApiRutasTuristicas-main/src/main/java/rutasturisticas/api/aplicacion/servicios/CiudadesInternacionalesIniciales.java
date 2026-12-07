package rutasturisticas.api.aplicacion.servicios;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import rutasturisticas.api.dominio.entidades.Ciudad;
import rutasturisticas.api.dominio.entidades.Pais;
import rutasturisticas.api.infraestructura.repositorios.ICiudadRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IPaisRepositorio;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class CiudadesInternacionalesIniciales implements ApplicationRunner {

    private static final List<CiudadInicial> CIUDADES = List.of(
            new CiudadInicial("Reino Unido", "GB", "Londres", -0.1278, 51.5074),
            new CiudadInicial("Italia", "IT", "Roma", 12.4964, 41.9028),
            new CiudadInicial("España", "ES", "Barcelona", 2.1734, 41.3851),
            new CiudadInicial("Turquía", "TR", "Estambul", 28.9784, 41.0082),
            new CiudadInicial("Grecia", "GR", "Atenas", 23.7275, 37.9838),
            new CiudadInicial("Egipto", "EG", "El Cairo", 31.2357, 30.0444),
            new CiudadInicial("Sudáfrica", "ZA", "Ciudad del Cabo", 18.4241, -33.9249),
            new CiudadInicial("Marruecos", "MA", "Marrakech", -7.9811, 31.6295),
            new CiudadInicial("Estados Unidos", "US", "Nueva York", -74.0060, 40.7128),
            new CiudadInicial("Estados Unidos", "US", "Los Ángeles", -118.2437, 34.0522),
            new CiudadInicial("México", "MX", "Ciudad de México", -99.1332, 19.4326),
            new CiudadInicial("Brasil", "BR", "Río de Janeiro", -43.1729, -22.9068),
            new CiudadInicial("Argentina", "AR", "Buenos Aires", -58.3816, -34.6037),
            new CiudadInicial("Perú", "PE", "Lima", -77.0428, -12.0464),
            new CiudadInicial("Japón", "JP", "Tokio", 139.6917, 35.6895),
            new CiudadInicial("Japón", "JP", "Kioto", 135.7681, 35.0116),
            new CiudadInicial("China", "CN", "Pekín", 116.4074, 39.9042),
            new CiudadInicial("Tailandia", "TH", "Bangkok", 100.5018, 13.7563),
            new CiudadInicial("Singapur", "SG", "Singapur", 103.8198, 1.3521),
            new CiudadInicial("Emiratos Árabes Unidos", "AE", "Dubái", 55.2708, 25.2048),
            new CiudadInicial("India", "IN", "Nueva Delhi", 77.2090, 28.6139),
            new CiudadInicial("Corea del Sur", "KR", "Seúl", 126.9780, 37.5665),
            new CiudadInicial("Australia", "AU", "Sídney", 151.2093, -33.8688),
            new CiudadInicial("Nueva Zelanda", "NZ", "Auckland", 174.7633, -36.8485));

    private final IPaisRepositorio paisRepositorio;
    private final ICiudadRepositorio ciudadRepositorio;

    public CiudadesInternacionalesIniciales(
            IPaisRepositorio paisRepositorio,
            ICiudadRepositorio ciudadRepositorio) {
        this.paisRepositorio = paisRepositorio;
        this.ciudadRepositorio = ciudadRepositorio;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, Pais> paisesPorCodigo = new HashMap<>();
        Map<String, Pais> paisesPorNombre = new HashMap<>();
        for (Pais pais : paisRepositorio.findAll()) {
            if (pais.getCodigoalfa2() != null) {
                paisesPorCodigo.put(pais.getCodigoalfa2().toUpperCase(Locale.ROOT), pais);
            }
            paisesPorNombre.put(clave(pais.getNombre()), pais);
        }

        Map<String, Ciudad> ciudadesExistentes = new HashMap<>();
        for (Ciudad ciudad : ciudadRepositorio.findAll()) {
            if (ciudad.getPais() != null) {
                ciudadesExistentes.put(claveCiudad(ciudad.getPais().getId(), ciudad.getNombre()), ciudad);
            }
        }

        for (CiudadInicial ciudad : CIUDADES) {
            Pais pais = obtenerPais(ciudad, paisesPorCodigo, paisesPorNombre);
            String claveCiudad = claveCiudad(pais.getId(), ciudad.nombre());
            if (!ciudadesExistentes.containsKey(claveCiudad)) {
                Ciudad nuevaCiudad = ciudadRepositorio.save(new Ciudad(
                        0,
                        ciudad.nombre(),
                        pais,
                        BigDecimal.valueOf(ciudad.longitud()),
                        BigDecimal.valueOf(ciudad.latitud())));
                ciudadesExistentes.put(claveCiudad, nuevaCiudad);
            }
        }
    }

    static List<CiudadInicial> ciudadesIniciales() {
        return CIUDADES;
    }

    private Pais obtenerPais(
            CiudadInicial ciudad,
            Map<String, Pais> paisesPorCodigo,
            Map<String, Pais> paisesPorNombre) {
        Pais pais = paisesPorCodigo.get(ciudad.codigoAlfa2());
        if (pais == null) {
            pais = paisesPorNombre.get(clave(ciudad.pais()));
        }
        if (pais == null) {
            pais = paisRepositorio.save(new Pais(0, ciudad.pais(), ciudad.codigoAlfa2()));
        } else if (pais.getCodigoalfa2() == null || pais.getCodigoalfa2().isBlank()) {
            pais.setCodigoalfa2(ciudad.codigoAlfa2());
            pais = paisRepositorio.save(pais);
        }

        paisesPorCodigo.put(ciudad.codigoAlfa2(), pais);
        paisesPorNombre.putIfAbsent(clave(pais.getNombre()), pais);
        paisesPorNombre.putIfAbsent(clave(ciudad.pais()), pais);
        return pais;
    }

    private String claveCiudad(int idPais, String nombre) {
        return idPais + ":" + clave(nombre);
    }

    private String clave(String valor) {
        return valor.trim().toLowerCase(Locale.ROOT);
    }

    record CiudadInicial(String pais, String codigoAlfa2, String nombre, double longitud, double latitud) {
    }
}
