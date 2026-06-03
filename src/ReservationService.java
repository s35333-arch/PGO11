import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
public class ReservationService {
    private List<Student> students = new ArrayList<>();
    private List<Equipment> equipmentList = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private DiscountPolicy discountPolicy;
    private int reservationCounter = 1;
    public ReservationService(DiscountPolicy discountPolicy) {
        this.discountPolicy = discountPolicy;
    }
    // Metody do inicjalizacji danych
    public void addStudent(Student student) { students.add(student); }
    public void addEquipment(Equipment eq) { equipmentList.add(eq); }
    public List<Student> getStudents() { return students; }
    public List<Equipment> getEquipmentList() { return equipmentList; }
    public Reservation createReservation(String studentId, String equipmentId, int days) throws ReservationException {
        if (days < 1 || days > 14) {
            throw new ReservationException("Liczba dni musi być w zakresie od 1 do 14.");
        }
        Student student = students.stream().filter(s -> s.getId().equals(studentId)).findFirst()
                .orElseThrow(() -> new ReservationException("Student o podanym ID nie istnieje."));
        Equipment equipment = equipmentList.stream().filter(e -> e.getId().equals(equipmentId)).findFirst()
                .orElseThrow(() -> new ReservationException("Sprzęt o podanym ID nie istnieje."));
        if (!equipment.isAvailable()) {
            throw new ReservationException("Sprzęt " + equipmentId + " nie jest obecnie dostępny.");
        }
        String resId = "R" + String.format("%03d", reservationCounter++);
        Reservation reservation = new Reservation(resId, student, equipment, days, discountPolicy);
        equipment.setAvailable(false);
        reservations.add(reservation);
        return reservation;
    }
    public void returnEquipment(String reservationId) throws ReservationException {
        Reservation res = reservations.stream().filter(r -> r.getId().equals(reservationId)).findFirst()
                .orElseThrow(() -> new ReservationException("Rezerwacja o podanym ID nie istnieje."));
        if (res.getStatus() != ReservationStatus.ACTIVE) {
            throw new ReservationException("Ta rezerwacja nie jest aktywna.");
        }
        res.setStatus(ReservationStatus.RETURNED);
        res.getEquipment().setAvailable(true);
        int pointsToAdd = (int) (res.getFinalCost() / 10);
        res.getStudent().addLoyaltyPoints(pointsToAdd);
        System.out.printf("Zwrócono sprzęt. Student otrzymał %d punkty/ów lojalnościowych.\n", pointsToAdd);
    }
    public void printActiveReservations() {
        System.out.println("--- AKTYWNE REZERWACJE ---");
        reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.ACTIVE)
                .forEach(r -> System.out.println(r.getDisplayText()));
    }
    public void printReport() {
        System.out.println("--- RAPORT ---");
        double totalRevenue = 0;
        System.out.println("Zakończone rezerwacje:");
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.RETURNED) {
                System.out.println(r.getDisplayText());
                totalRevenue += r.getFinalCost();
            }
        }
        System.out.printf("Łączny przychód: %.2f PLN\n", totalRevenue);
        System.out.println("\nStudent z największą liczbą punktów lojalnościowych:");
        students.stream()
                .max((s1, s2) -> Integer.compare(s1.getLoyaltyPoints(), s2.getLoyaltyPoints()))
                .ifPresent(s -> System.out.println(s.getDisplayText()));
    }
}