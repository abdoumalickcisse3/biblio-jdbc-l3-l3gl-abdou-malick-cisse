package sn.isi.biblio.model;

import java.time.LocalDate;

public class Loan {
    private Integer id;
    private int studentId;
    private int bookId;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int penalty;

    private String studentName;
    private String bookTitle;

    public Loan() { }

    public Loan(int studentId, int bookId) {
        this.studentId = studentId;
        this.bookId = bookId;
        this.loanDate = LocalDate.now();
        this.dueDate = this.loanDate.plusDays(14);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public int getPenalty() { return penalty; }
    public void setPenalty(int penalty) { this.penalty = penalty; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public boolean isActive() { return returnDate == null; }

    public boolean isOverdue() {
        return isActive() && dueDate != null && dueDate.isBefore(LocalDate.now());
    }

    public long daysLate() {
        if (!isOverdue()) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    @Override
    public String toString() {
        String etat = returnDate != null ? "rendu le " + returnDate
                : isOverdue() ? "EN RETARD de " + daysLate() + " j"
                : "en cours jusqu'au " + dueDate;
        return "[" + id + "] " + (studentName == null ? "etudiant " + studentId : studentName)
                + " -> " + (bookTitle == null ? "livre " + bookId : bookTitle)
                + " | emprunte le " + loanDate + " | " + etat
                + (penalty > 0 ? " | penalite " + penalty + " FCFA" : "");
    }
}
