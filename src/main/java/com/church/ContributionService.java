package com.church;

import java.time.LocalDate;
import java.util.List;

public class ContributionService {

    private final ContributionDAO dao = new ContributionDAO();

    public void addContribution(Contribution c) {
        dao.save(c);
    }

    public List<Contribution> getAll() {
        return dao.getAll();
    }

    public double getTotalForMember(Member m) {
        return dao.getAll().stream()
                .filter(c -> c.getMember().getId() == m.getId())
                .mapToDouble(Contribution::getAmount)
                .sum();
    }

    public double getMonthlyTotalForMember(Member m) {

        int month = LocalDate.now().getMonthValue();

        return dao.getAll().stream()
                .filter(c -> c.getMember().getId() == m.getId())
                .filter(c -> c.getDate().getMonthValue() == month)
                .mapToDouble(Contribution::getAmount)
                .sum();
    }
}