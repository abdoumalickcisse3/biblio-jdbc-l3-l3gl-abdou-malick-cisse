package sn.isi.biblio.service;

import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Set;

public class StudentService {

    private static final Set<String> LEVELS = Set.of("L1", "L2", "L3", "M1", "M2");

    private final StudentDao dao = new StudentDaoImpl();
    private final LoanDao loanDao = new LoanDaoImpl();

    public Student create(String number, String lastName, String firstName,
                          String email, String program, String level) {
        if (number == null || number.isBlank())    throw new BusinessRuleException("Matricule obligatoire.");
        if (lastName == null || lastName.isBlank()) throw new BusinessRuleException("Nom obligatoire.");
        if (firstName == null || firstName.isBlank()) throw new BusinessRuleException("Prenom obligatoire.");
        if (email == null || !email.contains("@"))  throw new BusinessRuleException("Email invalide.");
        if (level != null && !level.isBlank() && !LEVELS.contains(level)) {
            throw new BusinessRuleException("Niveau invalide : L1, L2, L3, M1 ou M2.");
        }
        dao.findByStudentNumber(number).ifPresent(s -> {
            throw new BusinessRuleException("Ce matricule existe deja.");
        });
        return dao.save(new Student(number.trim(), lastName.trim(), firstName.trim(),
                email.trim(), program, level));
    }

    public void delete(int id) {
        if (!loanDao.findByStudent(id).isEmpty()) {
            throw new BusinessRuleException("Suppression refusee : cet etudiant a des emprunts.");
        }
        if (!dao.deleteById(id)) throw new BusinessRuleException("Etudiant " + id + " introuvable.");
    }

    public List<Student> listAll() { return dao.findAll(); }

    public List<Student> searchByName(String keyword) { return dao.findByLastName(keyword); }

    public Student byNumber(String number) {
        return dao.findByStudentNumber(number)
                .orElseThrow(() -> new BusinessRuleException("Aucun etudiant avec ce matricule."));
    }

    public List<Loan> history(int studentId) { return loanDao.findByStudent(studentId); }
}
