import { h } from 'vue'
import { NButton, NInput, NSpace } from 'naive-ui'
import type { IJsonItem } from '../types'
import { isFunction } from 'lodash'

export function renderList(item: IJsonItem, fields: { [field: string]: any }) {
  const { props, field } = isFunction(item) ? item() : item
  const list = fields[field] || (fields[field] = [])

  const addItem = () => {
    if (!list.includes('')) {
      list.push('')
    }
  }
  const removeItem = (index: number) => list.splice(index, 1)

  return h('div', {}, [
    ...list.map((val: string, idx: number) =>
      h(NSpace, { align: 'center' }, {
        default: () => [
          h(NInput, {
            ...props,
            value: val,
            onUpdateValue: (v: string) => (list[idx] = v)
          }),
          h(NButton, { type: 'error', size: 'small', onClick: () => removeItem(idx) }, { default: () => 'Delete' })
        ]
      })
    ),
    h(NButton, { type: 'primary', size: 'small', onClick: addItem }, { default: () => 'AddItem' })
  ])
}