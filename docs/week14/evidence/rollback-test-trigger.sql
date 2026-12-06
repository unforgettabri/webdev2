-- DEVELOPMENT DATABASE ONLY. Run only after recording baseline appointment_count and appointment row count.
-- This trigger deliberately rejects the veterinarian counter update AFTER the appointment INSERT is flushed.
DELIMITER //
CREATE TRIGGER w14_force_vet_update_failure
BEFORE UPDATE ON clinic_veterinarians
FOR EACH ROW
BEGIN
  IF NEW.appointment_count > OLD.appointment_count THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'W14 controlled rollback test';
  END IF;
END//
DELIMITER ;

-- After the failed POST, verify no appointment row was added and the veterinarian count is unchanged.
-- Then ALWAYS remove the temporary trigger:
DROP TRIGGER IF EXISTS w14_force_vet_update_failure;
