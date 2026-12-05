import axios from 'axios'

const API_PATH = 'api/ingredientaccess/'

export default {
  list () { return axios.get(API_PATH).then(response => response.data) },
  create (name) { return axios.post(API_PATH, { name }) },
  rename (id, name) { return axios.put(API_PATH + id, { name }) },
  reorder (ids) { return axios.put(API_PATH + 'order', ids) },
  remove (id, users, ingredients) { return axios.delete(API_PATH + id, { data: { users, ingredients } }) }
}
