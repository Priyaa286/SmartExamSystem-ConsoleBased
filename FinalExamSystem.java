import java.io.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/* ===================== ENTITY ===================== */

class Topic {
    private String name;
    private int remainingMinutes;
    private boolean completed;

    public Topic(String name, int hours) {
        this.name = name;
        this.remainingMinutes = hours * 60;
        this.completed = false;
    }

    public String getName() { return name; }
    public int getRemainingMinutes() { return remainingMinutes; }
    public boolean isCompleted() { return completed; }

    public void setRemainingMinutes(int m) {
        remainingMinutes = m;
        if (m == 0) completed = true;
    }

    public void setCompleted(boolean c) { completed = c; }

    public int study(int minutes) {
        int used = Math.min(minutes, remainingMinutes);
        remainingMinutes -= used;
        if (remainingMinutes == 0) completed = true;
        return used;
    }
}

class Exam {
    private String name;
    private LocalDate date;
    private List<Topic> topics = new ArrayList<>();

    public Exam(String name, LocalDate date) {
        this.name = name;
        this.date = date;
    }

    public String getName() { return name; }
    public LocalDate getDate() { return date; }
    public List<Topic> getTopics() { return topics; }

    public void addTopic(Topic t) {
        topics.add(t);
    }
}

/* ===================== MANAGER ===================== */

class ExamManager {

    private Map<String, Exam> exams = new HashMap<>();
    private int dailyMinutes = 240;

    public void addExam(String name, LocalDate date) {
        exams.put(name.toLowerCase(), new Exam(name, date));
    }

    public void setDailyLimitHours(int hours) {
        dailyMinutes = Math.max(30, hours * 60);
    }

    public void addTopic(String examName, String topicName, int hours) {
        Exam e = exams.get(examName.toLowerCase());

        if (e != null) {
            e.addTopic(new Topic(topicName, hours));
        } else {
            System.out.println("Exam not found!");
        }
    }

    public void viewSubjects() {
        for (Exam e : exams.values()) {
            System.out.println("\nExam: " + e.getName() + " (" + e.getDate() + ")");

            for (Topic t : e.getTopics()) {
                System.out.println(" - " + t.getName() + " [" +
                        (t.isCompleted() ? "Completed" : t.getRemainingMinutes() + " mins") + "]");
            }
        }
    }

    public void generatePlan(String examName) {

        Exam exam = exams.get(examName.toLowerCase());

        if (exam == null) {
            System.out.println("Exam not found!");
            return;
        }

        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), exam.getDate());

        if (daysLeft <= 0) {
            System.out.println("Exam already passed!");
            return;
        }

        System.out.println("\nSmart Study Plan");
        System.out.println("Days Left: " + daysLeft);
        System.out.println("Daily Limit: " + dailyMinutes + " mins");

        for (int day = 1; day <= daysLeft; day++) {

            System.out.println("\nDay " + day + ":");

            int remaining = dailyMinutes;

            for (Topic t : exam.getTopics()) {

                if (!t.isCompleted() && remaining > 0) {

                    int used = t.study(remaining);

                    System.out.println(" - " + t.getName() + " (" + used + " mins)");

                    remaining -= used;
                }
            }

            if (remaining == dailyMinutes) {
                System.out.println(" - Revision / Practice");
            }
        }
    }

    public void markTopicCompleted(String examName, String topicName) {

        Exam e = exams.get(examName.toLowerCase());

        if (e != null) {
            for (Topic t : e.getTopics()) {
                if (t.getName().equalsIgnoreCase(topicName)) {
                    t.setRemainingMinutes(0);
                    t.setCompleted(true);
                    System.out.println("Topic marked completed.");
                    return;
                }
            }
        }

        System.out.println("Topic not found!");
    }

    public void showProgress() {

        System.out.println("\n----- Progress -----");

        for (Exam e : exams.values()) {

            int total = e.getTopics().size();
            int done = 0;

            for (Topic t : e.getTopics()) {
                if (t.isCompleted()) done++;
            }

            if (total > 0) {
                System.out.println(e.getName() + " → " + (done * 100 / total) + "%");
            }
        }
    }

    /* ================= FILE ================= */

    public void saveToFile() {
        try (BufferedWriter w = new BufferedWriter(new FileWriter("final_exam.txt"))) {

            for (Exam e : exams.values()) {

                w.write("EXAM," + e.getName() + "," + e.getDate());
                w.newLine();

                for (Topic t : e.getTopics()) {
                    w.write("TOPIC," + e.getName() + "," + t.getName() + "," +
                            t.getRemainingMinutes() + "," + t.isCompleted());
                    w.newLine();
                }
            }

            System.out.println("Data saved!");

        } catch (IOException e) {
            System.out.println("Error saving!");
        }
    }

    public void loadFromFile() {
        try (BufferedReader r = new BufferedReader(new FileReader("final_exam.txt"))) {

            String line;

            while ((line = r.readLine()) != null) {

                String[] p = line.split(",");

                if (p[0].equals("EXAM")) {
                    addExam(p[1], LocalDate.parse(p[2]));
                }

                else if (p[0].equals("TOPIC")) {

                    Exam e = exams.get(p[1].toLowerCase());

                    Topic t = new Topic(p[2], 0);
                    t.setRemainingMinutes(Integer.parseInt(p[3]));
                    t.setCompleted(Boolean.parseBoolean(p[4]));

                    e.addTopic(t);
                }
            }

            System.out.println("Data loaded!");

        } catch (IOException e) {
            System.out.println("No previous data found.");
        }
    }
}

/* ===================== MAIN ===================== */

public class FinalExamSystem {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ExamManager manager = new ExamManager();

        manager.loadFromFile();

        while (true) {

            System.out.println("\n===== Smart Exam Preparation System =====");
            System.out.println("1. Set Exam Date");
            System.out.println("2. Set Daily Study Limit");
            System.out.println("3. Add Exam");
            System.out.println("4. Add Topic");
            System.out.println("5. View Subjects");
            System.out.println("6. Generate Study Plan");
            System.out.println("7. Mark Topic Completed");
            System.out.println("8. View Progress");
            System.out.println("9. Save Data");
            System.out.println("10. Exit");

            System.out.print("Choose: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {

                case 1:
                    System.out.print("Exam Name: ");
                    String en = sc.nextLine();
                    System.out.print("Date (YYYY-MM-DD): ");
                    manager.addExam(en, LocalDate.parse(sc.nextLine()));
                    break;

                case 2:
                    System.out.print("Daily Hours: ");
                    manager.setDailyLimitHours(sc.nextInt());
                    sc.nextLine();
                    break;

                case 3:
                    System.out.print("Exam Name: ");
                    manager.addExam(sc.nextLine(), LocalDate.now());
                    break;

                case 4:
                    System.out.print("Exam: ");
                    String ex = sc.nextLine();
                    System.out.print("Topic: ");
                    String t = sc.nextLine();
                    System.out.print("Hours: ");
                    int h = sc.nextInt();
                    sc.nextLine();
                    manager.addTopic(ex, t, h);
                    break;

                case 5:
                    manager.viewSubjects();
                    break;

                case 6:
                    System.out.print("Exam: ");
                    manager.generatePlan(sc.nextLine());
                    break;

                case 7:
                    System.out.print("Exam: ");
                    String e = sc.nextLine();
                    System.out.print("Topic: ");
                    String tt = sc.nextLine();
                    manager.markTopicCompleted(e, tt);
                    break;

                case 8:
                    manager.showProgress();
                    break;

                case 9:
                    manager.saveToFile();
                    break;

                case 10:
                    System.out.println("Good luck 🔥");
                    return;
            }
        }
    }
}

