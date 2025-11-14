package com.example.kyrsach.services;

import com.example.kyrsach.dao.PriceHistoryDAO;
import com.example.kyrsach.dao.SecurityDAO;
import com.example.kyrsach.dao.SecurityTypeDAO;
import com.example.kyrsach.models.PriceHistory;
import com.example.kyrsach.models.Security;
import com.example.kyrsach.models.SecurityType;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.utils.Validator;

import java.time.LocalDate;
import java.util.List;

public class SecurityService {
    private SecurityDAO securityDAO;
    private SecurityTypeDAO securityTypeDAO;
    private PriceHistoryDAO priceHistoryDAO;

    public SecurityService() {
        this.securityDAO = new SecurityDAO();
        this.securityTypeDAO = new SecurityTypeDAO();
        this.priceHistoryDAO = new PriceHistoryDAO();
    }

    public List<Security> getAllSecurities() {
        return securityDAO.getAllSecurities();
    }

    public List<SecurityType> getAllSecurityTypes() {
        return securityTypeDAO.getAllSecurityTypes();
    }

    public List<Security> getSecuritiesByType(int typeId) {
        return securityDAO.getSecuritiesByType(typeId);
    }

    public Security getSecurityById(int id) {
        return securityDAO.getSecurityById(id);
    }

    public SecurityType getSecurityTypeById(int id) {
        return securityTypeDAO.getSecurityTypeById(id);
    }

    public List<PriceHistory> getPriceHistory(int securityId) {
        return priceHistoryDAO.getPriceHistoryBySecurity(securityId);
    }

    public boolean updateSecurityPrice(int securityId, double newPrice) {
        if (!Validator.isPositiveNumber(newPrice)) {
            Logger.warning("Попытка установки некорректной цены: " + newPrice);
            return false;
        }

        Security security = securityDAO.getSecurityById(securityId);
        if (security == null) {
            Logger.warning("Ценная бумага с ID " + securityId + " не найдена");
            return false;
        }

        PriceHistory priceHistory = new PriceHistory();
        priceHistory.setSecurityId(securityId);
        priceHistory.setPrice(newPrice);
        priceHistory.setDate(LocalDate.now());

        double oldPrice = security.getCurrentPrice();
        if (oldPrice > 0) {
            double changePercent = ((newPrice - oldPrice) / oldPrice) * 100;
            priceHistory.setChangePercent(Math.round(changePercent * 100.0) / 100.0);
        }

        boolean historyAdded = priceHistoryDAO.addPriceHistory(priceHistory);
        if (!historyAdded) {
            Logger.warning("Не удалось добавить запись в историю цен для ценной бумаги ID " + securityId);
        }

        return securityDAO.updateSecurityPrice(securityId, newPrice);
    }

    public PriceHistory getLatestPrice(int securityId) {
        return priceHistoryDAO.getLatestPrice(securityId);
    }

    public double calculatePriceChange(int securityId) {
        List<PriceHistory> history = getPriceHistory(securityId);
        if (history.size() < 2) {
            return 0.0;
        }

        double currentPrice = history.get(0).getPrice();
        double previousPrice = history.get(1).getPrice();

        return ((currentPrice - previousPrice) / previousPrice) * 100;
    }
}