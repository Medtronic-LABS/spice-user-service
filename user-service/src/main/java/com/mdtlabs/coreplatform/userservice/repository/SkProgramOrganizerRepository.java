package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.SkProgramOrganizer;

/**
 * <p>
 * Repository for the PO &lt;-&gt; SK mapping ({@code sk_po} table).
 * </p>
 *
 * <p>
 * Rows are effective-dated, so every finder here is scoped to <em>open</em> rows
 * ({@code effectiveTo IS NULL}). Closed rows are history and must not be returned to callers
 * asking "who is mapped to whom"; a query without that predicate would resurrect every past
 * assignment. There are deliberately no delete methods - unmapping closes a row rather than
 * removing it (see {@link SkProgramOrganizer}).
 * </p>
 */
@Repository
public interface SkProgramOrganizerRepository extends JpaRepository<SkProgramOrganizer, Long> {

    /**
     * <p>
     * The Shasthya Kormi's current Program Organizer mapping, if any.
     * </p>
     *
     * <p>
     * At most one row can match: {@code uk_sk_po_unique_open_sk} enforces one open mapping per SK
     * across all POs. Returned as a list so a violation surfaces as unexpected data rather than an
     * {@code IncorrectResultSizeDataAccessException} deep in a read path.
     * </p>
     *
     * @param skId The Shasthya Kormi user ID.
     * @return The open mapping row for this SK, empty when the SK is unmapped.
     */
    List<SkProgramOrganizer> findBySkIdAndEffectiveToIsNull(Long skId);

    /**
     * <p>
     * Every open row belonging to a Program Organizer - the SK mappings <em>and</em> the marker
     * row, which has a {@code null} {@code skId}. Callers that want only real SK mappings should
     * use {@link #findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(Long)}; this one exists for the
     * paths that close everything belonging to a PO (deactivation, deletion).
     * </p>
     *
     * @param poId The Program Organizer user ID.
     * @return The PO's open rows, empty when none exist.
     */
    List<SkProgramOrganizer> findByPoIdAndEffectiveToIsNull(Long poId);

    /**
     * <p>
     * The Program Organizer's current team: open rows with an actual SK, excluding the marker row.
     * </p>
     *
     * <p>
     * Prefer this over {@link #findByPoIdAndEffectiveToIsNull(Long)} anywhere the result feeds
     * {@code skId} into a user lookup - the marker row contributes a {@code null} that would be
     * passed straight to the query.
     * </p>
     *
     * @param poId The Program Organizer user ID.
     * @return The PO's open SK mapping rows, empty when the PO has no SKs.
     */
    List<SkProgramOrganizer> findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(Long poId);

    /**
     * <p>
     * The Program Organizer's open marker row, if one exists. Used to decide whether a marker row
     * still needs to be opened rather than inserting blindly, which would violate
     * {@code uk_sk_po_unique_open_marker}.
     * </p>
     *
     * @param poId The Program Organizer user ID.
     * @return The open marker row for this PO, empty when none exists.
     */
    List<SkProgramOrganizer> findByPoIdAndSkIdIsNullAndEffectiveToIsNull(Long poId);

    /**
     * <p>
     * Open mappings for a batch of Shasthya Kormis, resolving linking status for a whole picker
     * list in one query rather than per SK.
     * </p>
     *
     * @param skIds The Shasthya Kormi user IDs to look up.
     * @return The open mapping rows among those SKs; SKs with no open mapping are simply absent.
     */
    List<SkProgramOrganizer> findBySkIdInAndEffectiveToIsNull(List<Long> skIds);

    /**
     * <p>
     * Every open row these users appear in, on either side of the mapping - as the Shasthya Kormi,
     * as the Program Organizer, or as the Program Organizer on a marker row.
     * </p>
     *
     * <p>
     * This is what the deactivate and delete cascade runs on. It deliberately does not care which
     * role the user holds: a cascade that queried only one side would silently leave the other
     * open, and the caller would have to know whether it was closing an SK or a PO to pick the
     * right query. One query over both sides makes the cascade correct for a user holding either
     * role, and for the marker row that has no {@code skId} at all.
     * </p>
     *
     * @param userIds The user IDs being deactivated or deleted.
     * @return The open rows involving any of them, empty when there are none.
     */
    @Query("SELECT skPo FROM SkProgramOrganizer skPo WHERE skPo.effectiveTo IS NULL "
            + "AND (skPo.skId IN :userIds OR skPo.poId IN :userIds)")
    List<SkProgramOrganizer> findOpenRowsForUsers(@Param("userIds") List<Long> userIds);

    /**
     * <p>
     * The subset of these Program Organizers that already hold an open marker row. Used by the
     * reactivation path to insert a marker row only for those that need one.
     * </p>
     *
     * @param poIds The Program Organizer user IDs.
     * @return Their open marker rows, empty when none exist.
     */
    List<SkProgramOrganizer> findByPoIdInAndSkIdIsNullAndEffectiveToIsNull(List<Long> poIds);
}
