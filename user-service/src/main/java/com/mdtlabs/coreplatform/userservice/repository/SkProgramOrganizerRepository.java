package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.SkProgramOrganizer;

/**
 * <p>
 * Repository for the SK &lt;-&gt; PO direct mapping ({@code sk_po} table). The table has no
 * surrogate id or active/deleted flags yet, so "one PO per SK" is enforced at the service
 * layer (delete then insert) rather than via a DB constraint or soft delete.
 * </p>
 */
@Repository
public interface SkProgramOrganizerRepository
        extends JpaRepository<SkProgramOrganizer, SkProgramOrganizer.SkProgramOrganizerId> {

    /**
     * <p>
     * Retrieves the Program Organizer mapping row(s) for a Shasthya Kormi user. Expected to be
     * at most one row under the current one-PO-per-SK business rule.
     * </p>
     *
     * @param skId The Shasthya Kormi user ID.
     * @return The mapping rows for this SK, empty when none exist.
     */
    List<SkProgramOrganizer> findBySkId(Long skId);

    /**
     * <p>
     * Retrieves the Shasthya Kormi mapping row(s) for a Program Organizer user.
     * </p>
     *
     * @param poId The Program Organizer user ID.
     * @return The SK mapping rows tagged to this PO, empty when none exist.
     */
    List<SkProgramOrganizer> findByPoId(Long poId);

    /**
     * <p>
     * Removes all Program Organizer mapping row(s) for a Shasthya Kormi user.
     * </p>
     *
     * @param skId The Shasthya Kormi user ID.
     */
    void deleteBySkId(Long skId);
}
