package main;

public class PaymentRequest {

    public enum Status { PENDING, ACCEPTED, DECLINED }

    private final String requesterUsername;   // the person asking for money (receives it)
    private final String payerUsername;       // the person being asked (pays it)
    private final double amount;
    private Status status;

    public PaymentRequest(String requesterUsername, String payerUsername, double amount) {
        this.requesterUsername = requesterUsername;
        this.payerUsername = payerUsername;
        this.amount = amount;
        this.status = Status.PENDING;
    }

    public String getRequesterUsername() { return requesterUsername; }
    public String getPayerUsername() { return payerUsername; }
    public double getAmount() { return amount; }
    public Status getStatus() { return status; }
    public boolean isPending() { return status == Status.PENDING; }

    void setStatus(Status status) { this.status = status; }
}
