import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class Main {
    static final int N = 5;

    // ===== način unosa =====
    static final boolean AUTO_LOAD = true; // true = TXT, false = interaktivno

    static final Student[] STUDENTI = new Student[N];
    static final Professor[] PROFESORI = new Professor[N];
    static final Course[] KOLEGIJI = new Course[N];
    static final Enrollment[] UPISI = new Enrollment[N];
    static final Person[] OSOBE = new Person[N*2]; // polimorfizam

    static final Scanner sc = new Scanner(System.in);
    static final DateTimeFormatter IN_FMT  = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    static final DateTimeFormatter OUT_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

    // TXT putanje
    static final Path STUDENTS_TXT   = Path.of("data", "students.txt");
    static final Path PROFESSORS_TXT = Path.of("data", "professors.txt");
    static final Path COURSES_TXT    = Path.of("data", "courses.txt");
    static final Path ENROLL_TXT     = Path.of("data", "enrollments.txt");

    public static void main(String[] args) {
        System.out.println("=== LV2 – OOP + TXT + izbornik (array-only) ===");

        if (AUTO_LOAD) {
            System.out.println("[MODE] Automatsko učitavanje iz TXT");
            boolean sOk = loadStudentsFromTxt();
            boolean pOk = loadProfessorsFromTxt();
            boolean cOk = loadCoursesFromTxt();
            boolean eOk = loadEnrollmentsFromTxt();
            if (!sOk) unosStudenata();
            if (!pOk) unosProfesora();
            if (!cOk) unosKolegija();
            if (!eOk) povezivanjeUpisa();
        } else {
            System.out.println("[MODE] Interaktivni unos");
            unosStudenata();
            unosProfesora();
            unosKolegija();
            povezivanjeUpisa();
        }

        // polimorfno popuni OSOBE
        for (int i=0;i<N;i++){ OSOBE[i]=STUDENTI[i]; OSOBE[i+N]=PROFESORI[i]; }

        runMenu();
        System.out.println("\nGotovo.");
    }

    // ================= IZBORNIK =================
    static void runMenu(){
        while(true){
            System.out.println("\n--- GLAVNI IZBORNIK (LV2) ---");
            System.out.println("1) Ispis svih studenata");
            System.out.println("2) Ispis svih profesora");
            System.out.println("3) Ispis svih kolegija");
            System.out.println("4) Ispis svih upisa");
            System.out.println("5) Pretraga studenata (prezime sadrži) [FOR]");
            System.out.println("6) Filtriraj kolegije (ECTS >= min) [WHILE]");
            System.out.println("7) Pronađi upise po šifri kolegija [DO-WHILE]");
            System.out.println("8) Ispis svih osoba (polimorfno Person[])");
            System.out.println("9) Najmlađa osoba (MAX po birthYear)");
            System.out.println("10) Ponovno učitaj TXT (uz dopunu interaktivno)");
            System.out.println("0) Izlaz");
            System.out.print("Odabir: ");
            int ch = safeInt();
            switch(ch){
                case 1 -> { printAllStudents(); pause(); }
                case 2 -> { printAllProfessors(); pause(); }
                case 3 -> { printAllCourses(); pause(); }
                case 4 -> { printAllEnrollments(); pause(); }
                case 5 -> { pretragaStudenataFor(); pause(); }
                case 6 -> { pretragaKolegijaWhile(); pause(); }
                case 7 -> { pretragaUpisaDoWhile(); pause(); }
                case 8 -> { ispisiSveOsobePolimorfno(); pause(); }
                case 9 -> { najmladjaOsoba(); pause(); }
                case 10 -> { reloadFromTxtWithFallback(); pause(); }
                case 0 -> { return; }
                default -> System.out.println("Nepoznata opcija.");
            }
        }
    }
    static void pause(){ System.out.print("\n[ENTER za nastavak]"); sc.nextLine(); }

    static void reloadFromTxtWithFallback(){
        System.out.println("\n[RELOAD] ponovo učitavam iz TXT...");
        boolean sOk = loadStudentsFromTxt();
        boolean pOk = loadProfessorsFromTxt();
        boolean cOk = loadCoursesFromTxt();
        boolean eOk = loadEnrollmentsFromTxt();
        if (!sOk) { System.out.println("[RELOAD] dopunjavam studente interaktivno."); unosStudenata(); }
        if (!pOk) { System.out.println("[RELOAD] dopunjavam profesore interaktivno."); unosProfesora(); }
        if (!cOk) { System.out.println("[RELOAD] dopunjavam kolegije interaktivno."); unosKolegija(); }
        if (!eOk) { System.out.println("[RELOAD] dopunjavam upise interaktivno."); povezivanjeUpisa(); }
        for (int i=0;i<N;i++){ OSOBE[i]=STUDENTI[i]; OSOBE[i+N]=PROFESORI[i]; }
        System.out.println("[RELOAD] gotovo.");
    }

    // ================= ISPISI =================
    static void printAllStudents(){
        System.out.println("\n--- Svi studenti ---");
        for (int i=0;i<N;i++){
            Student s = STUDENTI[i];
            if (s!=null){
                Address a = s.getAddress();
                System.out.printf("%d) %s, god.%d, %s; %s, %s%n",
                        i, s.toString(), s.getBirthYear(),
                        (a==null? "[nema adrese]" : (a.street()+", "+a.city()+" "+a.zip())),
                        s.getEmail(), s.getPhone());
            } else System.out.printf("%d) [prazno]%n", i);
        }
    }
    static void printAllProfessors(){
        System.out.println("\n--- Svi profesori ---");
        for (int i=0;i<N;i++){
            Professor p = PROFESORI[i];
            if (p!=null){
                Address a = p.getAddress();
                System.out.printf("%d) %s, god.%d, %s; %s, %s%n",
                        i, p.toString(), p.getBirthYear(),
                        (a==null? "[nema adrese]" : (a.street()+", "+a.city()+" "+a.zip())),
                        p.getEmail(), p.getPhone());
            } else System.out.printf("%d) [prazno]%n", i);
        }
    }
    static void printAllCourses(){
        System.out.println("\n--- Svi kolegiji ---");
        for (int i=0;i<N;i++){
            Course c = KOLEGIJI[i];
            if (c!=null) System.out.printf("%d) %s%n", i, c.toString());
            else System.out.printf("%d) [prazno]%n", i);
        }
    }
    static void printAllEnrollments(){
        System.out.println("\n--- Svi upisi ---");
        for (int i=0;i<N;i++){
            Enrollment e = UPISI[i];
            if (e!=null && e.getStudent()!=null && e.getCourse()!=null && e.getDateTime()!=null){
                System.out.printf("%d) %s%n", i, e.toString(OUT_FMT));
            } else if (e!=null){
                System.out.printf("%d) [nepotpun upis]%n", i);
            } else System.out.printf("%d) [prazno]%n", i);
        }
    }

    // ================= TXT LOAD =================
    static boolean loadStudentsFromTxt(){
        if (!Files.exists(STUDENTS_TXT)) { System.out.println("[INFO] nema " + STUDENTS_TXT); return false; }
        System.out.println("[LOAD] " + STUDENTS_TXT);
        try {
            int count=0;
            for (String line: Files.readAllLines(STUDENTS_TXT)){
                String L = line.trim();
                if (L.isEmpty() || L.startsWith("#")) continue;
                if (L.toLowerCase().startsWith("jmbag;")) continue;
                String[] p = L.split(";");
                if (p.length < 9) { System.out.println("[WARN] premalo polja: " + L); continue; }
                Student s = new Student();
                s.setJmbag(p[0].trim());
                s.setFirstName(p[1].trim());
                s.setLastName(p[2].trim());
                try { s.setBirthYear(Integer.parseInt(p[3].trim())); }
                catch(NumberFormatException ex){ System.out.println("[WARN] godina nije broj: "+p[3]); continue; }
                s.setEmail(p[4].trim());
                s.setPhone(p[5].trim());
                s.setAddress(new Address(p[6].trim(), p[7].trim(), p[8].trim()));
                STUDENTI[count++] = s;
                if (count==N) break;
            }
            if (count < N) {
                System.out.println("[WARN] učitano studenata: " + count + " < " + N);
                for (int i=count;i<N;i++) unosStudentaInteractiveNaIndex(i);
            }
            return true;
        } catch (IOException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return false;
        }
    }

    static boolean loadProfessorsFromTxt(){
        if (!Files.exists(PROFESSORS_TXT)) { System.out.println("[INFO] nema " + PROFESSORS_TXT); return false; }
        System.out.println("[LOAD] " + PROFESSORS_TXT);
        try {
            int count=0;
            for (String line: Files.readAllLines(PROFESSORS_TXT)){
                String L = line.trim();
                if (L.isEmpty() || L.startsWith("#")) continue;
                if (L.toLowerCase().startsWith("ime;")) continue;
                String[] p = L.split(";");
                if (p.length < 9) { System.out.println("[WARN] premalo polja: " + L); continue; }
                Professor pr = new Professor();
                pr.setFirstName(p[0].trim());
                pr.setLastName(p[1].trim());
                try { pr.setBirthYear(Integer.parseInt(p[2].trim())); }
                catch(NumberFormatException ex){ System.out.println("[WARN] godina nije broj: "+p[2]); continue; }
                pr.setTitle(p[3].trim());
                pr.setEmail(p[4].trim());
                pr.setPhone(p[5].trim());
                pr.setAddress(new Address(p[6].trim(), p[7].trim(), p[8].trim()));
                PROFESORI[count++] = pr;
                if (count==N) break;
            }
            if (count < N) {
                System.out.println("[WARN] učitano profesora: " + count + " < " + N);
                for (int i=count;i<N;i++) unosProfesoraInteractiveNaIndex(i);
            }
            return true;
        } catch (IOException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return false;
        }
    }

    static boolean loadCoursesFromTxt(){
        if (!Files.exists(COURSES_TXT)) { System.out.println("[INFO] nema " + COURSES_TXT); return false; }
        System.out.println("[LOAD] " + COURSES_TXT);
        try {
            int count=0;
            for (String line: Files.readAllLines(COURSES_TXT)){
                String L = line.trim();
                if (L.isEmpty() || L.startsWith("#")) continue;
                if (L.toLowerCase().startsWith("sifra;")) continue;
                String[] p = L.split(";");
                if (p.length < 3) { System.out.println("[WARN] premalo polja: " + L); continue; }
                String sifra = p[0].trim();
                String naziv = p[1].trim();
                int ects;
                try { ects = Integer.parseInt(p[2].trim()); }
                catch(NumberFormatException ex){ System.out.println("[WARN] ects nije broj: "+p[2]); continue; }
                KOLEGIJI[count++] = new Course.Builder().sifra(sifra).naziv(naziv).ects(ects).build();
                if (count==N) break;
            }
            if (count < N) {
                System.out.println("[WARN] učitano kolegija: " + count + " < " + N);
                for (int i=count;i<N;i++) unosKolegijaInteractiveNaIndex(i);
            }
            return true;
        } catch (IOException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return false;
        }
    }

    static boolean loadEnrollmentsFromTxt(){
        if (!Files.exists(ENROLL_TXT)) { System.out.println("[INFO] nema " + ENROLL_TXT); return false; }
        System.out.println("[LOAD] " + ENROLL_TXT);
        try {
            int count=0;
            for (String line: Files.readAllLines(ENROLL_TXT)){
                String L = line.trim();
                if (L.isEmpty() || L.startsWith("#")) continue;
                if (L.toLowerCase().startsWith("jmbag;")) continue;
                String[] p = L.split(";");
                if (p.length < 3) { System.out.println("[WARN] premalo polja: " + L); continue; }

                String jmbag = p[0].trim();
                String sifra  = p[1].trim();
                String datum  = p[2].trim();

                Student s = findStudentByJmbag(jmbag);
                Course  c = findCourseBySifra(sifra);
                if (s==null || c==null){ System.out.println("[WARN] nije pronađen student ili kolegij: " + L); continue; }

                LocalDateTime dt;
                try { dt = LocalDateTime.parse(datum, IN_FMT); }
                catch(DateTimeParseException ex){ System.out.println("[WARN] krivi datum: "+datum); continue; }

                Enrollment e = new Enrollment();
                e.setStudent(s); e.setCourse(c); e.setDateTime(dt);
                UPISI[count++] = e;
                if (count==N) break;
            }
            if (count < N) {
                System.out.println("[WARN] učitano upisa: " + count + " < " + N);
                for (int i=count;i<N;i++) povezivanjeUpisaInteractiveNaIndex(i);
            }
            return true;
        } catch (IOException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return false;
        }
    }

    static Student findStudentByJmbag(String j){
        for (int i=0;i<N;i++){ Student s=STUDENTI[i]; if (s!=null && j.equalsIgnoreCase(s.getJmbag())) return s; }
        return null;
    }
    static Course findCourseBySifra(String code){
        for (int i=0;i<N;i++){ Course c=KOLEGIJI[i]; if (c!=null && code.equalsIgnoreCase(c.getSifra())) return c; }
        return null;
    }

    // ================= INTERAKTIVNI UNOSI =================
    static void unosStudenata(){ System.out.println("\n[INPUT] Studenti:"); for (int i=0;i<N;i++) unosStudentaInteractiveNaIndex(i); }
    static void unosStudentaInteractiveNaIndex(int i){
        Student s = new Student();
        s.setJmbag(safeNonEmpty("JMBAG: "));
        s.setFirstName(safeNonEmpty("Ime: "));
        s.setLastName(safeNonEmpty("Prezime: "));
        s.setBirthYear(safeIntRange("Godina rođenja (1970-2015): ",1970,2015));
        s.setEmail(safeNonEmpty("Email: "));
        s.setPhone(safeNonEmpty("Telefon: "));
        s.setAddress(new Address(safeNonEmpty("Ulica: "), safeNonEmpty("Grad: "), safeNonEmpty("Poštanski: ")));
        STUDENTI[i]=s;
    }

    static void unosProfesora(){ System.out.println("\n[INPUT] Profesori:"); for (int i=0;i<N;i++) unosProfesoraInteractiveNaIndex(i); }
    static void unosProfesoraInteractiveNaIndex(int i){
        Professor p = new Professor();
        p.setFirstName(safeNonEmpty("Ime: "));
        p.setLastName(safeNonEmpty("Prezime: "));
        p.setBirthYear(safeIntRange("Godina rođenja (1950-1995): ",1950,1995));
        p.setTitle(safeNonEmpty("Naslov (npr. doc.dr.sc.): "));
        p.setEmail(safeNonEmpty("Email: "));
        p.setPhone(safeNonEmpty("Telefon: "));
        p.setAddress(new Address(safeNonEmpty("Ulica: "), safeNonEmpty("Grad: "), safeNonEmpty("Poštanski: ")));
        PROFESORI[i]=p;
    }

    static void unosKolegija(){ System.out.println("\n[INPUT] Kolegiji:"); for (int i=0;i<N;i++) unosKolegijaInteractiveNaIndex(i); }
    static void unosKolegijaInteractiveNaIndex(int i){
        String sifra = safeNonEmpty("Šifra: ");
        String naziv = safeNonEmpty("Naziv: ");
        int ects = safeIntRange("ECTS (1-15): ",1,15);
        KOLEGIJI[i] = new Course.Builder().sifra(sifra).naziv(naziv).ects(ects).build();
    }

    static void povezivanjeUpisa(){ System.out.println("\n[INPUT] Upisi:"); for (int i=0;i<N;i++) povezivanjeUpisaInteractiveNaIndex(i); }
    static void povezivanjeUpisaInteractiveNaIndex(int i){
        Enrollment e = new Enrollment();
        int si = safeIndex("Index studenta (0-"+(N-1)+"): ");
        int ci = safeIndex("Index kolegija (0-"+(N-1)+"): ");
        System.out.print("Datum upisa (YYYY-MM-DD HH:mm): ");
        LocalDateTime dt = safeDateTime(IN_FMT);
        e.setStudent(STUDENTI[si]); e.setCourse(KOLEGIJI[ci]); e.setDateTime(dt);
        UPISI[i]=e;
    }

    // ================= PRETRAGE (for/while/do-while) + POLIMORFIZAM + MAX =================
    static void pretragaStudenataFor(){
        System.out.print("\nPretraga studenata (prezime sadrži): ");
        String q = sc.nextLine().toLowerCase();
        System.out.println("Rezultati (FOR):");
        for (int i=0;i<N;i++){
            Student s = STUDENTI[i];
            if (s!=null && s.getLastName()!=null && s.getLastName().toLowerCase().contains(q)){
                System.out.println("- " + s.toString());
            }
        }
    }
    static void pretragaKolegijaWhile(){
        int min = safeIntRange("\nPrikaži kolegije s ECTS >= (1-15): ",1,15);
        System.out.println("Rezultati (WHILE):");
        int i=0; while(i<N){
            Course c = KOLEGIJI[i];
            if (c!=null && c.getEcts()>=min) System.out.println("- " + c.toString());
            i++;
        }
    }
    static void pretragaUpisaDoWhile(){
        System.out.print("\nPronađi upise za kolegij (šifra): ");
        String code = sc.nextLine().trim();
        System.out.println("Rezultati (DO-WHILE):");
        int i=0; do {
            Enrollment e = UPISI[i];
            if (e!=null && e.getCourse()!=null && code.equalsIgnoreCase(e.getCourse().getSifra())){
                System.out.println("- " + e.toString(OUT_FMT));
            }
            i++;
        } while(i<N);
    }
    static void ispisiSveOsobePolimorfno(){
        System.out.println("\nSve osobe (Person[]):");
        for (int i=0;i<OSOBE.length;i++){
            Person p = OSOBE[i];
            if (p==null) continue;
            String role = (p instanceof AcademicRole ar) ? ar.roleName() : p.getRole();
            System.out.println("- ["+role+"] " + p.getFullName() + ", rođ. " + p.getBirthYear());
        }
    }
    static void najmladjaOsoba(){
        Person best=null;
        for (int i=0;i<OSOBE.length;i++){
            Person p = OSOBE[i];
            if (p==null) continue;
            if (best==null || p.getBirthYear()>best.getBirthYear()) best=p;
        }
        if (best!=null){
            String role = (best instanceof AcademicRole ar) ? ar.roleName() : best.getRole();
            System.out.println("\nNajmlađa osoba: ["+role+"] " + best.getFullName() + " (" + best.getBirthYear() + ")");
        }
    }

    // ================= HELPERI =================
    static int safeInt(){
        while(true){
            String s = sc.nextLine().trim();
            try { return Integer.parseInt(s); }
            catch(NumberFormatException e){ System.out.print("Unesi cijeli broj: "); }
        }
    }
    static int safeIntRange(String prompt,int min,int max){
        while(true){
            System.out.print(prompt);
            int v = safeInt();
            if (v>=min && v<=max) return v;
            System.out.printf("Vrijednost mora biti u rasponu %d-%d.%n",min,max);
        }
    }
    static String safeNonEmpty(String prompt){
        while(true){
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Vrijednost ne smije biti prazna.");
        }
    }
    static LocalDateTime safeDateTime(DateTimeFormatter fmt){
        while(true){
            String s = sc.nextLine().trim();
            try { return LocalDateTime.parse(s, fmt); }
            catch(DateTimeParseException e){ System.out.print("Format nije dobar. Pokušaj opet (YYYY-MM-DD HH:mm): "); }
        }
    }
    static int safeIndex(String prompt){
        while(true){
            System.out.print(prompt);
            int i = safeInt();
            if (i>=0 && i<N) return i;
            System.out.printf("Indeks mora biti u rasponu 0-%d. Pokušaj opet.%n",(N-1));
        }
    }
}
