export const getRestrictionLevels = (state) => state.restrictionLevels
export const getRestrictionLevelName = (state) => (id) => state.restrictionLevels.find(level => level.id === id)?.name
