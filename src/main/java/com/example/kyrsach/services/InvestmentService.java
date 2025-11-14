package com.example.kyrsach.services;

import com.example.kyrsach.dao.InvestmentDAO;
import com.example.kyrsach.dao.SecurityDAO;
import com.example.kyrsach.models.Investment;
import com.example.kyrsach.models.Security;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.utils.Validator;

import java.time.LocalDate;
import java.util.List;

public class InvestmentService {
    private InvestmentDAO investmentDAO;
    private SecurityDAO securityDAO;

    public InvestmentService() {
        this.investmentDAO = new InvestmentDAO();
        this.securityDAO = new SecurityDAO();
    }

    public List<Investment> getAllInvestments() {
        return investmentDAO.getAllInvestments();
    }

    public List<Investment> getInvestmentsByClient(int clientId) {
        return investmentDAO.getInvestmentsByClient(clientId);
    }

    public List<Investment> getActiveInvestments() {
        return investmentDAO.getActiveInvestments();
    }

    public boolean addInvestment(Investment investment) {
        if (!validateInvestment(investment)) {
            return false;
        }

        Security security = securityDAO.getSecurityById(investment.getSecurityId());
        if (security == null) {
            Logger.warning("Ценная бумага с ID " + investment.getSecurityId() + " не найдена");
            return false;
        }

        double quantity = investment.getAmount() / security.getCurrentPrice();
        investment.setQuantity(quantity);
        investment.setPurchasePrice(security.getCurrentPrice());

        if (investment.getTermMonths() != null) {
            double annualRate = 0.08;
            double profit = investment.getAmount() * annualRate * (investment.getTermMonths() / 12.0);
            investment.setExpectedProfit(profit);
        }

        if (investment.getInvestmentDate() == null) {
            investment.setInvestmentDate(LocalDate.now());
        }

        return investmentDAO.addInvestment(investment);
    }

    public boolean updateInvestmentProfit(int investmentId, double actualProfit) {
        if (!Validator.isPositiveNumber(actualProfit)) {
            Logger.warning("Попытка установки отрицательной прибыли");
            return false;
        }

        return investmentDAO.updateInvestmentProfit(investmentId, actualProfit);
    }

    public boolean closeInvestment(int investmentId) {
        return investmentDAO.closeInvestment(investmentId);
    }

    public double calculateTotalInvestments() {
        List<Investment> investments = getActiveInvestments();
        return investments.stream()
                .mapToDouble(Investment::getAmount)
                .sum();
    }

    public double calculateTotalProfit() {
        List<Investment> investments = getActiveInvestments();
        return investments.stream()
                .mapToDouble(Investment::getActualProfit)
                .sum();
    }

    private boolean validateInvestment(Investment investment) {
        if (investment.getClientId() <= 0) {
            Logger.warning("Попытка создания инвестиции с некорректным ID клиента");
            return false;
        }

        if (investment.getSecurityId() <= 0) {
            Logger.warning("Попытка создания инвестиции с некорректным ID ценной бумаги");
            return false;
        }

        if (!Validator.isPositiveNumber(investment.getAmount())) {
            Logger.warning("Попытка создания инвестиции с некорректной суммой: " + investment.getAmount());
            return false;
        }

        if (investment.getTermMonths() != null && investment.getTermMonths() <= 0) {
            Logger.warning("Попытка создания инвестиции с некорректным сроком: " + investment.getTermMonths());
            return false;
        }

        return true;
    }
}