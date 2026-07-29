public List<LoanAccount> getOverdueLoans(List<LoanAccount> accounts) {
    List<LoanAccount> result = new ArrayList<>();
   // FIX: Initialize result list to avoid NullPointerException.
    for (LoanAccount account : accounts) {
        if (account.getDueDate() != null && account.getDueDate().before(new Date())) {
            // FIX: added a null check on getDueDate() since restructured
            // accounts may have a null dueDate, which previously caused
            // an NPE on .before().
            if (account.getOutstandingBalance() > 0) {
                result.add(account);
            }
        }
    }
    return result;
}