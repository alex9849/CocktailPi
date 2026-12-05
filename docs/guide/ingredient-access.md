# Ingredient Access

Ingredient Access is independent of a user's system role. A role controls which operations a user can perform; Ingredient Access controls which concrete ingredients may be used when ordering drinks. It does not add a new authentication mode or change existing roles.

## Configuration

Open **Ingredient Management** and scroll to the **Ingredient Access** section below Ingredients. Admins can create, rename, reorder and delete classifications. The highest classification is at the top; higher classifications include every lower classification. There are no predefined custom classifications. Unrestricted is permanent and is the default for existing and new users and ingredients. On a user it grants all ingredient access; on an ingredient it permits any user whose role permits ordering. An administrator must deliberately classify every ingredient that needs restriction. Alcohol content is not an automatic access rule.

Assign a classification in the existing User Editor and a minimum classification in the existing Ingredient Editor. Both editors always show Ingredient Access, including when Unrestricted is the only option. The User Management and Ingredients tables display the current classification. Ingredient groups remain substitution containers: their concrete children determine access. Deleting a classification requires explicit replacement selections for any assigned users and ingredients. Reassignment and deletion are transactional.

## Ordering

Recipe lists are filtered before pagination. A recipe with a fixed inaccessible ingredient is hidden, and a group-based recipe is visible only if a permitted concrete child exists. Only permitted group members are offered in the order dialog; automatic replacement selection also excludes restricted children. Removing an inaccessible ingredient via order customisation is not a way to bypass the check. All orders, including direct ingredient orders and repeated orders, are validated again on the server before production. Event mode remains an independent filter. The ordinary role-based restrictions on administration and direct pump maintenance remain unchanged.

Recipe creators can switch their existing recipe list to management mode for their own recipes; admins can manage all recipes. This is an editing view, not a way to order inaccessible ingredients. Consumption amounts and statistics are unchanged. Import/export of individual recipes and ingredients does not carry access assignments between installations; full database backup/restore includes them.

## Initial development validation

Run the existing backend tests and the new IngredientAccessTest, frontend lint including translation validation, and Playwright. Manually verify classification creation, reordering, reassignment, both editors, light/dark themes, restricted lists and substitution behavior in both normal and simple views. Use simulated hardware. Unrestricted does not prevent alcohol access: classify all intended restrictions before allowing real users to dispense. Existing recipe availability indicators and shopping advice use upstream stock calculations; actual permission checks at order time are authoritative.
