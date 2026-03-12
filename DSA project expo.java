import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

/* ---------------- ENUMS ---------------- */

enum Role {
    STUDENT,
    TEACHER
}

enum AttendanceStatus {
    PRESENT,
    LATE,
    ABSENT
}

/* ---------------- PERSON CLASS ---------------- */

// CO6: Program development using Object Oriented Design
abstract class Person {

    int id;
    String name;
    Role role;

    Person(int id, String name, Role role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public String toString() {
        return role + " | ID: " + id + " | Name: " + name;
    }
}

/* ---------------- STUDENT CLASS ---------------- */

// CO6: Application development using classes and inheritance
class Student extends Person {

    String department;
    int semester;

    Student(int id, String name, String department, int semester) {
        super(id, name, Role.STUDENT);
        this.department = department;
        this.semester = semester;
    }

    public String toString() {
        return super.toString() + " | Dept: " + department + " | Sem: " + semester;
    }
}

/* ---------------- TEACHER CLASS ---------------- */

// CO6: Application development using classes
class Teacher extends Person {

    String subject;

    Teacher(int id, String name, String subject) {
        super(id, name, Role.TEACHER);
        this.subject = subject;
    }

    public String toString() {
        return super.toString() + " | Subject: " + subject;
    }
}

/* ---------------- ATTENDANCE RECORD ---------------- */

// CO2: Linked List Node implementation
class AttendanceRecord {

    int personId;
    String date;
    String time;
    String subject;
    AttendanceStatus status;

    AttendanceRecord next; // CO2: pointer for singly linked list

    AttendanceRecord(int personId, String date, String time,
                     String subject, AttendanceStatus status) {

        this.personId = personId;
        this.date = date;
        this.time = time;
        this.subject = subject;
        this.status = status;
    }

    public String toString() {
        return date + " " + time + " | " + subject + " | " + status;
    }
}

/* ---------------- LINKED LIST ---------------- */

// CO2: Abstract Data Type using Singly Linked List
class AttendanceList {

    AttendanceRecord head;

    void addRecord(AttendanceRecord record) {

        if (head == null) {
            head = record; // CO2: insert operation
            return;
        }

        AttendanceRecord temp = head;

        while (temp.next != null) { // CO1: traversal O(n)
            temp = temp.next;
        }

        temp.next = record;
    }

    List<AttendanceRecord> getByPerson(int id) {

        List<AttendanceRecord> list = new ArrayList<>(); // CO4: Java Collection List

        AttendanceRecord temp = head;

        while (temp != null) { // CO1: linear search

            if (temp.personId == id)
                list.add(temp);

            temp = temp.next;
        }

        return list;
    }

    boolean alreadyMarked(int id, String date, String subject) {

        AttendanceRecord temp = head;

        while (temp != null) { // CO1: search algorithm

            if (temp.personId == id &&
                temp.date.equals(date) &&
                temp.subject.equals(subject))
                return true;

            temp = temp.next;
        }

        return false;
    }
}

/* ---------------- MAIN CLASS ---------------- */

// CO4: Hash based data structure for fast lookup
public class SmartAttendanceSystem {

    static Map<Integer, Person> users = new HashMap<>(); // CO4: HashMap

    static AttendanceList attendanceList = new AttendanceList(); // CO2

    static Scanner sc = new Scanner(System.in);

    // ---------------- CO3 IMPLEMENTATION ----------------
    // Stack → Undo last attendance
    static Stack<AttendanceRecord> attendanceStack = new Stack<>();

    // Queue → Attendance processing workflow
    static Queue<Integer> attendanceQueue = new LinkedList<>();
    // ----------------------------------------------------

    static String today() {
        return LocalDate.now().toString();
    }

    static String currentTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public static void main(String[] args) {

        int choice;

        do {

            System.out.println("\n===== SMART ATTENDANCE SYSTEM =====");
            System.out.println("1. Add Student");
            System.out.println("2. Add Teacher");
            System.out.println("3. View Users");
            System.out.println("4. Mark Attendance");
            System.out.println("5. View Attendance by Person");
            System.out.println("6. Attendance Percentage");
            System.out.println("7. Defaulters (<75%)");
            System.out.println("8. Full Report");
            System.out.println("9. Process Attendance Queue (CO3)");
            System.out.println("10. Undo Last Attendance (CO3)");
            System.out.println("0. Exit");

            System.out.print("Enter Choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:

                    System.out.print("Enter Student ID: ");
                    int sid = sc.nextInt();

                    System.out.print("Enter Name: ");
                    String name = sc.next();

                    System.out.print("Enter Department: ");
                    String dept = sc.next();

                    System.out.print("Enter Semester: ");
                    int sem = sc.nextInt();

                    users.put(sid, new Student(sid, name, dept, sem)); // CO4

                    System.out.println("Student Added Successfully");
                    break;

                case 2:

                    System.out.print("Enter Teacher ID: ");
                    int tid = sc.nextInt();

                    System.out.print("Enter Name: ");
                    String tname = sc.next();

                    System.out.print("Enter Subject: ");
                    String subject = sc.next();

                    users.put(tid, new Teacher(tid, tname, subject)); // CO4

                    System.out.println("Teacher Added Successfully");
                    break;

                case 3:

                    System.out.println("\n--- USERS ---");

                    for (Person p : users.values()) // CO4 collection traversal
                        System.out.println(p);

                    break;

                case 4:

                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();

                    if (!users.containsKey(id)) { // CO4 search
                        System.out.println("User Not Found");
                        break;
                    }

                    System.out.print("Enter Subject: ");
                    String sub = sc.next();

                    if (attendanceList.alreadyMarked(id, today(), sub)) { // CO1
                        System.out.println("Attendance already marked today");
                        break;
                    }

                    System.out.println("Select Status:");
                    System.out.println("1. PRESENT");
                    System.out.println("2. LATE");
                    System.out.println("3. ABSENT");

                    int s = sc.nextInt();

                    AttendanceStatus status = AttendanceStatus.values()[s - 1];

                    AttendanceRecord record =
                            new AttendanceRecord(
                                    id,
                                    today(),
                                    currentTime(),
                                    sub,
                                    status);

                    attendanceList.addRecord(record); // CO2

                    attendanceStack.push(record); // CO3 Stack

                    attendanceQueue.add(id); // CO3 Queue

                    System.out.println("Attendance Marked Successfully");
                    break;

                case 5:

                    System.out.print("Enter Person ID: ");
                    int pid = sc.nextInt();

                    List<AttendanceRecord> records =
                            attendanceList.getByPerson(pid);

                    for (AttendanceRecord r : records)
                        System.out.println(r);

                    break;

                case 6:

                    System.out.print("Enter ID: ");
                    int uid = sc.nextInt();

                    List<AttendanceRecord> rec =
                            attendanceList.getByPerson(uid);

                    if (rec.isEmpty()) {
                        System.out.println("No records found");
                        break;
                    }

                    long presentCount =
                            rec.stream()
                                    .filter(r -> r.status == AttendanceStatus.PRESENT
                                            || r.status == AttendanceStatus.LATE)
                                    .count();

                    double percentage =
                            presentCount * 100.0 / rec.size();

                    System.out.println("Attendance Percentage: " + percentage + "%");
                    break;

                case 7:

                    System.out.println("--- Defaulters ---");

                    for (Person person : users.values()) {

                        List<AttendanceRecord> r =
                                attendanceList.getByPerson(person.id);

                        if (r.isEmpty())
                            continue;

                        long pres =
                                r.stream()
                                        .filter(x -> x.status == AttendanceStatus.PRESENT
                                                || x.status == AttendanceStatus.LATE)
                                        .count();

                        double pct = pres * 100.0 / r.size();

                        if (pct < 75)
                            System.out.println(person.name + " -> " + pct + "%");
                    }

                    break;

                case 8:

                    System.out.print("Enter ID: ");
                    int rid = sc.nextInt();

                    Person p = users.get(rid);

                    if (p == null) {
                        System.out.println("User not found");
                        break;
                    }

                    System.out.println("Attendance Report for " + p.name);

                    List<AttendanceRecord> r =
                            attendanceList.getByPerson(rid);

                    for (AttendanceRecord recd : r)
                        System.out.println(recd);

                    break;

                // CO3 Queue
                case 9:

                    if (attendanceQueue.isEmpty()) {
                        System.out.println("No attendance in queue");
                    } else {
                        int processed = attendanceQueue.poll();
                        System.out.println("Processed attendance for ID: " + processed);
                    }

                    break;

                // CO3 Stack
                case 10:

                    if (attendanceStack.isEmpty()) {
                        System.out.println("Nothing to undo");
                    } else {
                        AttendanceRecord last = attendanceStack.pop();
                        System.out.println("Last attendance removed for ID: " + last.personId);
                    }

                    break;

                case 0:
                    System.out.println("System Closed");
                    break;

                default:
                    System.out.println("Invalid Choice");

            }

        } while (choice != 0);
    }
}