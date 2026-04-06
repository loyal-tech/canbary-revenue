package com.adopt.revenuemanagement.core.repository.customer;

import com.adopt.revenuemanagement.core.controller.invoice.postpaid.MvnoDebitDocDetailsPojo;
import com.adopt.revenuemanagement.core.dto.dbr.AggregateCount;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.server.CustomerData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomersRepository extends JpaRepository<Customers, Integer> {

//    @Query(value = "SELECT new com.adopt.revenuemanagement.core.data.DBResult(c.id, c.username) FROM Customers c where c.id =:custId")
//    List<DBResult> getAllByCustId(@Param("custId") Integer custId);

//    @Query(value = "SELECT c.id FROM Customers c where c.nextBillDate =:billDate and c.status =:status and c.customerType =:type")

//    Optional<Customers> findById(Integer id);
    @Query(value = "select custid from tblcustomers t where customertype = 'Postpaid' and cstatus = 'Active' and NEXTBILLDATE = ?1", nativeQuery = true)
    List<Integer> findAllByNextBillDateAndStatusAndCustomerType(LocalDate billDate, String status, String type);
//    List<Customers> findAddressesByCustomerId(Integer customerId);
//    boolean existsById(Integer customerId);
    @Query("SELECT c.username FROM Customers c where c.id = :custId")
    String findNameById(Integer custId);

    @Query("SELECT c.mvnoId FROM Customers c where c.id = :custId")
    Integer findMvnoIdById(Integer custId);

//    @Query(value = "Select rev.custid from tblcustomers rev Where rev.customertype = 'Postpaid' and rev.cstatus = 'Active' and date(rev.NEXTBILLDATE) = '2023-09-01' \n" +
//            "and rev.MVNOID =16 and (rev.servicearea_id  In (5));", nativeQuery = true)
//    List<Integer> getCustomersByQuery(@Param("nextbilldate") String nextbilldate,@Param("custType") String custType,@Param("serviceareaIds") List<Integer> serviceareaIds ,@Param("custType") Integer mvnoId);

    List<Customers> findAllByParentCustomersAndStatus(Customers parentCust,String status);

    @Query(value = "select * from tblcustomers  where custid = :custId", nativeQuery = true)
    Customers getByCustomerId(@Param("custId") Integer custId);

    @Query("SELECT c.status FROM Customers c where c.id = :custId")
    String findStatusById(Integer custId);
    @Query(value = "select custname from tblcustomers where custid= :customerId",nativeQuery = true)
    String findCustomerName(@Param("customerId") Integer CustomerId);

    @Query(value = "select username from tblcustomers where custid= :Id",nativeQuery = true)
    String findUsernameById(Integer Id);

    @Query(value = "select * from tblcustomers t where t.servicearea_id IN :serviceAreaIds and partnerid != 1 and (MVNOID = 1 or (MVNOID = :mvnoId and BUID in :buIds))", nativeQuery = true)
    List<Customers> findByServiceAreaIdInA(@Param("serviceAreaIds") List<Long> serviceAreaIds,@Param("mvnoId") Integer mvnoId, @Param("buIds") List buIds);

    @Query(value = "select * from tblcustomers t where t.servicearea_id IN :serviceAreaIds and partnerid != 1 and MVNOID in :mvnoIds", nativeQuery = true)
    List<Customers> findByServiceAreaIdInA(@Param("serviceAreaIds") List<Long> serviceAreaIds,@Param("mvnoIds") List mvnoIds);

    List<Customers> findAllByParentCustomers(Customers customers);

    @Query(value = "SELECT MVNOID AS mvnoId, BUID AS buId, servicearea_id AS serviceAreaId FROM tblcustomers WHERE custid in :custIds GROUP BY MVNOID, BUID, servicearea_id",nativeQuery = true)
    List<AggregateCount> getAllByAggregateByDate(@Param("custIds") List<BigInteger> custIds);

    @Query("select c.id from Customers c where c.isDeleted = false and c.mvnoId =:mvnoId")
    List<Integer> getCustIdFromMvnoId(Integer mvnoId);

    @Query("SELECT c.custtype FROM Customers c where c.id = :custId")
    String findCustTypeId(Integer custId);

    @Query(value = "SELECT parentcustid \n" +
            "FROM tblcustomers \n" +
            "WHERE custid IN (SELECT custid FROM tbltcustomerservicemapping WHERE custid IN :custIds AND invoice_type ='Group') \n" +
            "AND parentcustid IS NOT NULL\n",nativeQuery = true)
    List<Integer> findParentIds(@Param("custIds") List<BigInteger> custIds);

    List<Customers> findAllByIdIn(List<Integer> custIds);

    @Query("SELECT c.id FROM Customers c where c.custtype = :customerType")
    List<Integer> findAllIdByCusttypeIgnoreCase(@Param("customerType") String customerType);

    @Query(value = "select t.custid as id,t.lco_id as isLco,t.mvnoId as mvnoId,t.partnerid as partnerId,t.email as email,t.mobile as mobile,t.country_code as countryCode,t.buId as buId,t.customertype as custtype,t.username as username,t.password as password,t.staffid as staffId,t.CREATEDBYSTAFFID as createdById from tblcustomers t where t.custid=:subscriberId", nativeQuery = true)
    CustomerData findByCustomerId(@Param("subscriberId") Integer subscriberId);

    @Query("SELECT new Customers(" +
            "c.id, c.username, c.custname, c.status,c.mvnoId,c.buId,c.partner) " +
            "FROM Customers c " +
            "WHERE c.id = :id")
    Customers findCustomerById(@Param("id") Integer id);

//    @Query("SELECT new com.adopt.revenuemanagement.core.controller.invoice.postpaid.MvnoDebitDocDetailsPojo(t1.id, \n" +
//            "    t1.docnumber,\n" +
//            "    t1.customer.id,\n" +
//            "    t1.startdate,\n" +
//            "    t1.endate,\n" +
//            "    t1.totalamount ,\n" +
//            "    t2.username)\n" +
//            "FROM \n" +
//            "    DebitDocument t1\n" +
//            "JOIN \n" +
//            "    Customers t2  ON t1.customer = t2.id \n" +
//            "WHERE\n" +
//            "    t1.id IN :custDebitDocIds" )
//    List<MvnoDebitDocDetailsPojo> findInvoiceDetailsofCusMvno(@Param("custDebitDocIds") List<Integer> custDebitDocIds);

    @Modifying
    @Transactional
    @Query(value = "UPDATE tblcustomers set earlybilldate=:earlyBillDate WHERE custid=:custId",nativeQuery = true)
    Integer updateEarlyBillDate(@Param("custId") Integer custId,@Param("earlyBillDate") LocalDate earlyBillDate);

    List<Customers> findByAcctno(String acctno);

    List<Customers> findByAcctnoAndMvnoId(String acctno, Integer mvnoId);


    List<Customers> findByMobile(String phoneNumber);

    Optional<Customers> findByAcctnoAndMobile(String accountNo, String phoneNumber);

    @Query("SELECT c.id FROM Customers c where c.custtype = :customerType AND (c.status='Active' OR c.status='ACTIVE')")
    List<Integer> findAllIdByCustomertypeIgnoreCaseAndStatus(@Param("customerType") String customerType);

    @Query("SELECT c.id FROM Customers c " +
            "WHERE c.status NOT IN ('NewActivation', 'ActivationPending') " +
            "AND EXISTS (" +
            "   SELECT 1 FROM CreditDocument t " +
            "   WHERE t.customer.id = c.id " +
            "   AND t.status IN ('approved', 'Partialy Adjusted') " +
            "   AND t.type IN ('Payment', 'CREDITNOTE','transfer_up') " +
            ") " +
            "AND EXISTS (" +
            "   SELECT 1 FROM DebitDocument d " +
            "   WHERE d.customer.id = c.id AND d.isDelete = false " +
            "   AND d.paymentStatus IN ('Unpaid', 'Partialy Paid') " +
            ")")
    List<Integer> findCustomerByStatusAndCreditDocument();

    @Query("SELECT c FROM Customers c WHERE c.acctno = :accountNo AND c.mobile = :mobile")
    List<Customers> findByAcctnoAndMobiles(@Param("accountNo") String accountNo, @Param("mobile") String phoneNumber);

    @Query("SELECT c FROM Customers c WHERE c.acctno = :acctno AND c.mobile = :mobile")
    List<Customers> findUniqueCustomer(@Param("acctno") String acctno, @Param("mobile") String mobile);


    @Query("SELECT c.id FROM Customers c " +
            "WHERE c.status IN ('NewActivation', 'ActivationPending') " +
            "AND EXISTS (" +
            "   SELECT 1 FROM CreditDocument t " +
            "   WHERE t.customer.id = c.id " +
            "   AND t.status IN ('approved', 'Partialy Adjusted') " +
            "   AND t.type = 'Payment' " +
            ") " +
            "AND EXISTS (" +
            "   SELECT 1 FROM TrialDebitDocument d " +
            "   WHERE d.customer.id = c.id AND d.isDelete = false " +
            "   AND (d.paymentStatus IN ('Unpaid', 'Partialy Paid')  OR d.paymentStatus IS NULL) " +
            "   AND d.billrunstatus NOT IN ('Cancelled') "+
            ")")
    List<Integer> findTrialCustomerByStatusAndCreditDocument();

    @Query("SELECT c.id, c.renewPlanLimit, c.mvnoId FROM Customers c " +
            "WHERE c.status NOT IN ('NewActivation', 'ActivationPending') " +
            " AND LOWER(c.customerType) != 'postpaid' " +
            " AND EXISTS (" +
            "   SELECT 1 FROM DebitDocument d " +
            "   WHERE d.customer.id = c.id AND d.isDelete = false " +
            "   AND d.paymentStatus IN ('Fully Paid') " +
            ")")
    List<Object[]> findCustomerByStatusAndDebitDocument();

    @Modifying
    @Transactional
    @Query(value = "UPDATE tblcustomers SET earlybilldate = earlybilldate + INTERVAL :billCycle MONTH WHERE custid = :custId", nativeQuery = true)
    int updateEarlyBillDate(@Param("billCycle") int billCycle, @Param("custId") Integer custId);


    @Query("SELECT new Customers(" +
            "c.id, c.username, c.custname, c.status,c.mvnoId,c.buId) " +
            "FROM Customers c " +
            "WHERE c.id = :id")
    Customers findCustomerDataById(@Param("id") Integer id);


    @Query(value = "SELECT CASE WHEN LOWER(customertype) = 'prepaid' THEN 1 ELSE 0 END " +
            "FROM tblcustomers " +
            "WHERE custid = :custId",
            nativeQuery = true)
    Integer isCustomerPrepaid(@Param("custId") Integer custId);

    @Query("SELECT new Customers(" +
            "c.id, c.username, c.custname, c.status,c.mvnoId,c.buId,c.partner) " +
            "FROM Customers c " +
            "WHERE c.id = :id")
    Customers findCustomerDataByIdForPayment(@Param("id") Integer id);

    @Modifying
    @Transactional
    @Query(value = "UPDATE tblcustomers SET bill_day_updated = 0 WHERE custid = :custId", nativeQuery = true)
    int resetBillDayUpdatedFlagByCustId(@Param("custId") Integer custId);

    @Query("SELECT c.currency FROM Customers c WHERE c.id = :id")
    Optional<String> findCurrencyByCustomerId(@Param("id") Integer id);

    @Modifying
    @Transactional
    @Query(value = "UPDATE tblcustomers SET is_using_by_thread=true WHERE custid IN :custIds", nativeQuery = true)
    int updateIsUsingThreadByCustIds(@Param("custIds") List<BigInteger> custIds);

    @Query("SELECT c.id FROM Customers c " +
            "WHERE c.status NOT IN ('NewActivation', 'ActivationPending') " +
            "AND EXISTS (" +
            "   SELECT 1 FROM CreditDocument t, DebitDocument d " +
            "   WHERE t.toId = d.payableCustId " +
            "   AND d.customer.id = c.id " +
            "   AND d.isDelete = false " +
            "   AND d.paymentStatus IN ('Unpaid', 'Partialy Paid') " +
            "   AND t.status IN ('approved', 'Partialy Adjusted') " +
            "   AND t.type IN ('transfer_down', 'transfer','child_pay') " +
            ")")
    List<Integer> findCustomerByToIdMatchingPayableCustId();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE Customers c " +
            "SET c.status = 'Closed', " +
            "    c.cafApproveStatus = 'Closed', " +
            "    c.remarks = CONCAT('Customer closed due to plan expiry on ', CURRENT_TIMESTAMP) " +
            "WHERE c.id IN :custIds")
    int closeCustomersByIds(@Param("custIds") List<Integer> custIds);



    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(
            "UPDATE CustPlanMappping c " +
                    "SET c.custPlanStatus = 'STOP', " +
                    "    c.status = 'STOP', " +
                    "    c.stopServiceDate = CURRENT_DATE, " +
                    "    c.serviceHoldDate = CURRENT_TIMESTAMP, " +
                    "    c.remarks = CONCAT('Service stopped due to customer closure on ', CURRENT_TIMESTAMP) " +
                    "WHERE c.customer.id IN :custIds "
    )
    int stopAllPlansByCustomerIds(@Param("custIds") List<Integer> custIds);


}
