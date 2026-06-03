public class Reservation implements Displayable {
    private String id;
    private Student student;
    private Equipment equipment;
    private int days;
    private ReservationStatus status;
    private double finalCost; // Zapisana cena po zniżkach przy tworzeniu
    public Reservation(String id, Student student, Equipment equipment, int days, DiscountPolicy discountPolicy) {
        this.id = id;
        this.student = student;
        this.equipment = equipment;
        this.days = days;
        this.status = ReservationStatus.ACTIVE;
        this.finalCost = calculateTotalCost(discountPolicy);
    }
    public String getId() { return id; }
    public Student getStudent() { return student; }
    public Equipment getEquipment() { return equipment; }
    public ReservationStatus getStatus() { return status; }
    public double getFinalCost() { return finalCost; }
    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
    private double calculateTotalCost(DiscountPolicy discountPolicy) {
        double priceBeforeDiscount = equipment.calculateDailyPrice() * days;
        return discountPolicy.applyDiscount(student, priceBeforeDiscount);
    }
    @Override
    public String getDisplayText() {
        return String.format("Rezerwacja: %s | Status: %s | Dni: %d | Koszt: %.2f PLN\n  Student: %s\n  Sprzęt: %s",
                id, status, days, finalCost, student.getFullName(), equipment.getName());
    }
}