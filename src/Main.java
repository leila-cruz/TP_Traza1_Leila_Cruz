import Entidades.*;
import Repositorios.InMemoryRepository;

import java.time.LocalTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        // Inicializo "mini base de datos" en memoria
        InMemoryRepository<Empresa> repoEmpresa = new InMemoryRepository<>();

        System.out.println("======= DEMO DEL SISTEMA DE EMPRESAS Y SUCURSALES =======");

        // Creo un país y algunas provincias
        Pais argentina = Pais.builder()
                .nombre("Argentina")
                .build();

        Provincia provBsAs = Provincia.builder()
                .id(1L)
                .nombre("Buenos Aires")
                .pais(argentina)
                .build();
        Provincia provCba = Provincia.builder()
                .id(2L)
                .nombre("Córdoba")
                .pais(argentina)
                .build();
        // Localidades y domicilios
        Localidad caba = Localidad.builder()
                .id(1L)
                .nombre("CABA")
                .provincia(provBsAs)
                .build();
        Localidad laPlata = Localidad.builder()
                .id(2L)
                .nombre("La Plata")
                .provincia(provBsAs)
                .build();
        Localidad cbaCapital = Localidad.builder()
                .id(3L).nombre("Córdoba Capital")
                .provincia(provCba)
                .build();
        Localidad carlosPaz = Localidad.builder()
                .id(4L)
                .nombre("Villa Carlos Paz")
                .provincia(provCba)
                .build();

        Domicilio domCaba = Domicilio.builder()
                .id(1L)
                .calle("Av. Corrientes")
                .numero(1000).cp(1000)
                .localidad(caba)
                .build();
        Domicilio domLaPlata = Domicilio.builder()
                .id(2L)
                .calle("Calle 50")
                .numero(200)
                .cp(1900)
                .localidad(laPlata)
                .build();
        Domicilio domCba = Domicilio.builder()
                .id(3L).calle("Bv. San Juan")
                .numero(300).cp(5000)
                .localidad(cbaCapital)
                .build();
        Domicilio domCarlosPaz = Domicilio.builder()
                .id(4L)
                .calle("9 de Julio")
                .numero(400)
                .cp(5152)
                .localidad(carlosPaz)
                .build();

        // Sucursales (dos en BsAs, dos en Córdoba)
        Sucursal sucBsAs1 = Sucursal.builder().id(1L).nombre("Sucursal Microcentro")
                .horarioApertura(LocalTime.of(9, 0))
                .horarioCierre(LocalTime.of(18, 0))
                .esCasaMatriz(true)
                .domicilio(domCaba).build();

        Sucursal sucBsAs2 = Sucursal.builder().id(2L).nombre("Sucursal La Plata")
                .horarioApertura(LocalTime.of(9, 30))
                .horarioCierre(LocalTime.of(17, 30))
                .esCasaMatriz(false)
                .domicilio(domLaPlata).build();

        Sucursal sucCba3 = Sucursal.builder().id(3L).nombre("Sucursal Nueva Córdoba")
                .horarioApertura(LocalTime.of(8, 30))
                .horarioCierre(LocalTime.of(17, 0))
                .esCasaMatriz(true)
                .domicilio(domCba).build();

        Sucursal sucCba4 = Sucursal.builder().id(4L).nombre("Sucursal Carlos Paz")
                .horarioApertura(LocalTime.of(10, 0))
                .horarioCierre(LocalTime.of(19, 0))
                .esCasaMatriz(false)
                .domicilio(domCarlosPaz).build();

        // Empresas con sus sucursales
        Empresa empresaTech = Empresa.builder()
                .id(1L)
                .nombre("TechSolutions")
                .razonSocial("TechSolutions S.A.")
                .cuil(30765432109L)
                .sucursales(new HashSet<>(Set.of(sucBsAs1, sucBsAs2)))
                .build();

        Empresa empresaFood = Empresa.builder()
                .id(2L)
                .nombre("FoodMarket")
                .razonSocial("FoodMarket SRL")
                .cuil(20223344556L)
                .sucursales(new HashSet<>(Set.of(sucCba3, sucCba4)))
                .build();

        // Asocio sucursales a sus empresas
        sucBsAs1.setEmpresa(empresaTech);
        sucBsAs2.setEmpresa(empresaTech);
        sucCba3.setEmpresa(empresaFood);
        sucCba4.setEmpresa(empresaFood);

        // Guardo en repositorio
        repoEmpresa.save(empresaTech);
        repoEmpresa.save(empresaFood);

        // Muestro todas
        System.out.println("\n--- Listado de empresas registradas ---");
        repoEmpresa.findAll().forEach(System.out::println);

        // Buscar por ID
        Optional<Empresa> empresaEncontrada = repoEmpresa.findById(1L);
        empresaEncontrada.ifPresent(e -> System.out.println("Empresa encontrada por ID 1: " + e));


        // Buscar por nombre

        System.out.println("\nBuscando empresa por nombre 'TechSolutions'...");
        List<Empresa> busquedaNombre = repoEmpresa.genericFindByField("nombre", "TechSolutions");
        busquedaNombre.forEach(System.out::println);

        // Actualizar empresa
        Empresa empresaTechEditada = Empresa.builder()
                .id(1L)
                .nombre("TechSolutions Global")
                .razonSocial("TechSolutions Internacional S.A.")
                .cuil(30765432109L)
                .sucursales(empresaTech.getSucursales())
                .build();

        repoEmpresa.genericUpdate(1L, empresaTechEditada);
        System.out.println("\nEmpresa actualizada (ID=1):");
        repoEmpresa.findById(1L).ifPresent(System.out::println);

        // Eliminar empresa por ID
        repoEmpresa.genericDelete(1L);
        System.out.println("\nIntentando buscar la empresa eliminada (ID=1):");
        if (repoEmpresa.findById(1L).isEmpty()) {
            System.out.println("Confirmado: la empresa con ID=1 ya no existe.");
        }

        // Mostrar empresas restantes
        System.out.println("\n--- Empresas luego de la eliminación ---");
        List<Empresa> empresasRestantes = repoEmpresa.findAll();

        repoEmpresa.findAll().forEach(System.out::println);

        // Mostrar las sucursales de una empresa deerminada
        Optional<Empresa> empresa = repoEmpresa.findById(2L);
        if (empresa.isPresent()) {
            System.out.println("Sucursales de la empresa con ID "  + ": 2L");
            Set<Sucursal> sucursales = empresa.get().getSucursales();
            sucursales.forEach(System.out::println);
        } else {
            System.out.println("Empresa con ID " + " no encontrada.");
        }
}}