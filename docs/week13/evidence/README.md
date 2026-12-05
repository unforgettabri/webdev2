# Week 13 Evidence Checklist

Save genuine screenshots here after running the application with MySQL. Do not submit mockups.

- [ ] 01-browser-pet-list.png — live directory list.
- [ ] 02-browser-pet-details.png — selected pet detail.
- [ ] 03-network-list-response.png — GET /api/pets, status, query, Page JSON.
- [ ] 04-network-detail-response.png — GET /api/pets/{id}, status 200 and DTO.
- [ ] 05-empty-filter-state.png — species filter with no matches.
- [ ] 06-api-not-found.png — nonexistent pet ID and 404 JSON.
- [ ] 07-mysql-cross-check.png — SQL row matching browser/API fields.

SQL:
```sql
USE webdev2_lab7;
SELECT pet_id, name, species, age, owner_id
FROM clinic_pets
ORDER BY pet_id;
```
Redact credentials and personal data. Record actual test results in `../checkpoint.md`.
