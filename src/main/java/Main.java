import com.fasterxml.jackson.databind.ObjectMapper;
import models.Mascota;
import models.Visita;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import services.FicherosService;
import services.HibernateService;
import services.JdbcService;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    // Ajusta estas rutas y credenciales a tu entorno local
    private static final Path RUTA_JSON = Path.of("data/mascotas.json");
    private static final Path RUTA_AGENDA = Path.of("data/agenda.txt");
    private static final String URL_DB = "jdbc:mysql://localhost:3306/veterinaria";
    private static final String USER_DB = "root";
    private static final String PASS_DB = "";

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in);
             Connection connection = DriverManager.getConnection(URL_DB, USER_DB, PASS_DB);
             SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory()) {

            FicherosService ficherosService = new FicherosService(RUTA_JSON, new ObjectMapper());
            JdbcService jdbcService = new JdbcService(connection);
            HibernateService hibernateService = new HibernateService(sessionFactory);

            int opcion;
            do {
                mostrarMenu();
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1 -> probarLeerMascotas(ficherosService);
                    case 2 -> probarGenerarAgenda(sc, ficherosService);
                    case 3 -> probarImportarMascotas(ficherosService, jdbcService);
                    case 4 -> probarRegistrarVisita(sc, jdbcService);
                    case 5 -> probarFacturacionPorMascota(sc, jdbcService);
                    case 6 -> probarGuardarMascotaConVisitas(sc, hibernateService);
                    case 7 -> probarBuscarFichaCompleta(hibernateService);
                    case 8 -> probarMoverVisita(sc, hibernateService);
                    case 9 -> probarVisitasCaras(sc, hibernateService);
                    case 0 -> System.out.println("Saliendo...");
                    default -> System.out.println("Opción no válida.");
                }
            } while (opcion != 0);

        } catch (Exception e) {
            System.err.println("Error en la ejecución: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n=== CLÍNICA VETERINARIA - DEMOSTRACIÓN ===");
        System.out.println("--- FICHEROS ---");
        System.out.println("1. Leer mascotas desde JSON (memoria)");
        System.out.println("2. Generar agenda del día en TXT");
        System.out.println("--- JDBC ---");
        System.out.println("3. Importar mascotas del JSON a BD (sin duplicar)");
        System.out.println("4. Registrar visita (y actualizar última visita)");
        System.out.println("5. Consultar facturación total por mascota");
        System.out.println("--- HIBERNATE ---");
        System.out.println("6. Guardar mascota nueva con visitas");
        System.out.println("7. Mostrar fichas completas de mascotas");
        System.out.println("8. Mover visita de mascota");
        System.out.println("9. Listar visitas caras (ordenadas por importe)");
        System.out.println("0. Salir");
        System.out.print("Elige una opción: ");
    }

    private static void probarLeerMascotas(FicherosService ficherosService) {
        List<Mascota> mascotas = ficherosService.leerMascotas();
        System.out.println("Mascotas cargadas en memoria (" + mascotas.size() + "):");
        mascotas.forEach(m -> System.out.printf(" - %s (%s) | Dueño: %s | Visitas en JSON: %d%n",
                m.getNombre(), m.getEspecie(), m.getNombre_dueno(),
                m.getVisitas() != null ? m.getVisitas().size() : 0));
    }

    private static void probarGenerarAgenda(Scanner sc, FicherosService ficherosService) throws Exception {
        System.out.print("Introduce fecha de la agenda (YYYY-MM-DD): ");
        LocalDate fecha = LocalDate.parse(sc.nextLine());
        ficherosService.generarAgenda(fecha, RUTA_AGENDA);
        System.out.println("Agenda generada correctamente en: " + RUTA_AGENDA.toAbsolutePath());
    }

    private static void probarImportarMascotas(FicherosService ficherosService, JdbcService jdbcService) throws Exception {
        int nuevas = jdbcService.importarMascotas(ficherosService.leerMascotas());
        System.out.println("Importación finalizada. Mascotas nuevas insertadas: " + nuevas);
    }

    private static void probarRegistrarVisita(Scanner sc, JdbcService jdbcService) throws Exception {
        System.out.print("ID de la mascota: ");
        long mascotaId = Long.parseLong(sc.nextLine());
        System.out.print("Fecha (YYYY-MM-DD): ");
        LocalDate fecha = LocalDate.parse(sc.nextLine());
        System.out.print("Motivo: ");
        String motivo = sc.nextLine();
        System.out.print("Importe: ");
        double importe = Double.parseDouble(sc.nextLine());

        Mascota mascota = new Mascota();
        mascota.setId(mascotaId);

        Visita visita = new Visita();
        visita.setFecha(fecha);
        visita.setMotivo(motivo);
        visita.setImporte(importe);
        visita.setMascota_id(mascota);

        jdbcService.registrarVisita(visita);
        System.out.println("Visita registrada y ultima_visita actualizada.");
    }

    private static void probarFacturacionPorMascota(Scanner sc, JdbcService jdbcService) throws Exception {
        System.out.print("ID de la mascota: ");
        long mascotaId = Long.parseLong(sc.nextLine());
        double total = jdbcService.facturacionPorMascota(mascotaId);
        System.out.printf("Facturación total de la mascota %d: %.2f €%n", mascotaId, total);
    }

    private static void probarGuardarMascotaConVisitas(Scanner sc, HibernateService hibernateService) {
        Mascota m = new Mascota();
        System.out.print("Nombre mascota: ");
        m.setNombre(sc.nextLine());
        System.out.print("Especie: ");
        m.setEspecie(sc.nextLine());
        System.out.print("Fecha nacimiento (YYYY-MM-DD): ");
        m.setFecha_nacimiento(LocalDate.parse(sc.nextLine()));
        System.out.print("Nombre dueño: ");
        m.setNombre_dueno(sc.nextLine());
        System.out.print("Teléfono dueño: ");
        m.setTelefono_dueno(sc.nextLine());

        System.out.print("¿Cuántas visitas iniciales quieres añadirle?: ");
        int numVisitas = Integer.parseInt(sc.nextLine());

        for (int i = 1; i <= numVisitas; i++) {
            Visita v = new Visita();
            System.out.print("  Visita " + i + " - Fecha (YYYY-MM-DD): ");
            v.setFecha(LocalDate.parse(sc.nextLine()));
            System.out.print("  Visita " + i + " - Motivo: ");
            v.setMotivo(sc.nextLine());
            System.out.print("  Visita " + i + " - Importe: ");
            v.setImporte(Double.parseDouble(sc.nextLine()));
            m.getVisitas().add(v);
            m.setUltima_visita(v.getFecha());
        }

        hibernateService.guardarMascotaConVisitas(m);
        System.out.println("Mascota guardada con ID " + m.getId() + " y " + numVisitas + " visita(s).");
    }

    private static void probarBuscarFichaCompleta(HibernateService hibernateService) {
        List<Mascota> fichas = hibernateService.buscarFichaCompleta();
        for (Mascota m : fichas) {
            System.out.printf("%n[ID: %d] %s (%s) | Dueño: %s (%s) | Última visita: %s%n",
                    m.getId(), m.getNombre(), m.getEspecie(),
                    m.getNombre_dueno(), m.getTelefono_dueno(), m.getUltima_visita());

            if (m.getVisitas() == null || m.getVisitas().isEmpty()) {
                System.out.println("   Sin visitas registradas.");
            } else {
                for (Visita v : m.getVisitas()) {
                    System.out.printf("   -> [Visita ID: %d] %s | %s | %.2f €%n",
                            v.getId(), v.getFecha(), v.getMotivo(), v.getImporte());
                }
            }
        }
    }

    private static void probarMoverVisita(Scanner sc, HibernateService hibernateService) {
        System.out.print("ID de la visita a mover: ");
        long visitaId = Long.parseLong(sc.nextLine());
        System.out.print("ID de la mascota origen (equivocada): ");
        long origenId = Long.parseLong(sc.nextLine());
        System.out.print("ID de la mascota destino: ");
        long destinoId = Long.parseLong(sc.nextLine());

        hibernateService.moverVisita(visitaId, origenId, destinoId);
        System.out.println("Visita reasignada correctamente.");
    }

    private static void probarVisitasCaras(Scanner sc, HibernateService hibernateService) {
        System.out.print("Importe mínimo: ");
        double minimo = Double.parseDouble(sc.nextLine());

        List<Object[]> resultados = hibernateService.visitasCaras(minimo);
        System.out.println("Visitas que superan " + minimo + " €:");
        for (Object[] fila : resultados) {
            System.out.printf(" - %s | %s | %.2f € | Mascota: %s | Dueño: %s%n",
                    fila[0], fila[1], (Double) fila[2], fila[3], fila[4]);
        }
    }
}