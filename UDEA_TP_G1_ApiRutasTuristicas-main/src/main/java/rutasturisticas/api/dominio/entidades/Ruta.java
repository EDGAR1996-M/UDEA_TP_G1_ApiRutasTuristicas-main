package rutasturisticas.api.dominio.entidades;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "ruta", uniqueConstraints = {@UniqueConstraint(columnNames = {"idciudad", "nombre"})})
public class Ruta {

    @Id
    @GeneratedValue(strategy =  GenerationType.AUTO, generator = "ruta_id_seq")
    @SequenceGenerator(name = "ruta_id_seq", sequenceName = "ruta_id_seq", allocationSize = 1)
    @Column(name = "id")
    private int id;

    @Column(name = "nombre", length = 50, nullable = false)
    private String nombre;

    // Muchas rutas pertenecen a una Ciudad
    @ManyToOne
    @JoinColumn(name = "idciudad", nullable = false, foreignKey = @ForeignKey(name = "fkruta_idciudad"))
    private Ciudad ciudad; // 'ciudad' o 'ciudad' para evitar colisiones visuales, mapeado a idciudad

    // Muchas rutas tienen un Tipo de ruta
    @ManyToOne
    @JoinColumn(name = "idtipo", nullable = false, foreignKey = @ForeignKey(name = "fkruta_idtipo"))
    private Tipo tipo;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "region", length = 30)
    private String region;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ruta_trazado", joinColumns = @JoinColumn(name = "idruta"))
    @OrderColumn(name = "orden")
    private List<PuntoGeografico> trazado = new ArrayList<>();

    @Column(name = "fuente_trazado", length = 500)
    private String fuenteTrazado;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ruta_idioma", joinColumns = @JoinColumn(name = "idruta"))
    @Column(name = "codigo_idioma", length = 5)
    private Set<String> idiomasDisponibles = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ruta_traduccion", joinColumns = @JoinColumn(name = "idruta"))
    @MapKeyColumn(name = "codigo_idioma", length = 5)
    private Map<String, ContenidoTraducido> traducciones = new LinkedHashMap<>();

    public Ruta() {
    }

    public Ruta(int id, String nombre, Ciudad ciudad, Tipo tipo, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.tipo = tipo;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Ciudad getCiudad() {
        return ciudad;
    }

    public void setCiudad(Ciudad ciudad) {
        this.ciudad = ciudad;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public List<PuntoGeografico> getTrazado() {
        return trazado;
    }

    public void setTrazado(List<PuntoGeografico> trazado) {
        this.trazado = trazado;
    }

    public String getFuenteTrazado() {
        return fuenteTrazado;
    }

    public void setFuenteTrazado(String fuenteTrazado) {
        this.fuenteTrazado = fuenteTrazado;
    }

    public Set<String> getIdiomasDisponibles() {
        return idiomasDisponibles;
    }

    public void setIdiomasDisponibles(Set<String> idiomasDisponibles) {
        this.idiomasDisponibles = idiomasDisponibles;
    }

    public Map<String, ContenidoTraducido> getTraducciones() {
        return traducciones;
    }

    public void setTraducciones(Map<String, ContenidoTraducido> traducciones) {
        this.traducciones = traducciones;
    }

}
