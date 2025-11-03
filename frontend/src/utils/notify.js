import { Notify } from 'quasar'
export const success = (msg) => Notify.create({ type: 'positive', message: msg })
export const error = (msg) => Notify.create({ type: 'negative', message: msg })
