// The state of the shopping advisor page, so it looks the same when the user comes back from a recipe
export default {
  namespaced: true,
  state: () => ({
    recipes: null,
    collections: [],
    // 'shopping' | 'pumps' | 'analysis'
    mode: 'shopping',
    // 'all' | 'collection:<id>' | 'category:<id>'
    scope: 'all',
    count: 3,
    // null: all free pumps
    freePumps: null,
    onlyOwned: true,
    // [{id, name}]
    excluded: [],
    selectedIds: [],
    selectionFilter: { search: '', categoryId: null, collectionId: null },
    statusFilter: 'all',
    // the last result per mode
    results: {},
    // increased after a change of the bar or the pumps, so the results are loaded again
    revision: 0
  }),
  mutations: {
    update (state, values) {
      Object.assign(state, values)
    }
  }
}
