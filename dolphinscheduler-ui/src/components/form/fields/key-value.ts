import { h } from 'vue'
import { NButton, NInput, NSpace } from 'naive-ui'
import type { IJsonItem } from '../types'
import { isFunction } from 'lodash'

export function renderKeyValue(item: IJsonItem, fields: { [field: string]: any }) {
  const { field } = isFunction(item) ? item() : item

  if (!fields[field]) {
    fields[field] = {}
  }

  return h('div', {}, [
    ...Object.entries(fields[field] as Record<string, string>).map(([k, v]) =>
      h(NSpace, { align: 'center', style: 'margin-bottom: 8px' }, {
        default: () => [
          h(NInput, {
            placeholder: 'Key',
            value: k,
            onUpdateValue: (newKey: string) => {
              const val = fields[field][k]
              const newObj = { ...fields[field] }
              delete newObj[k]
              newObj[newKey] = val
              fields[field] = newObj
            }
          }),
          h(NInput, {
            placeholder: 'Value',
            value: v,
            onUpdateValue: (newVal: string) => {
              const newObj = { ...fields[field] }
              newObj[k] = newVal
              fields[field] = newObj
            }
          }),
          h(NButton, {
            type: 'error',
            size: 'small',
            onClick: () => {
              const newObj = { ...fields[field] }
              delete newObj[k]
              fields[field] = newObj
            }
          }, { default: () => 'Delete' })
        ]
      })
    ),

    h(NButton, {
      type: 'primary',
      size: 'small',
      onClick: () => {
        const newObj = { ...fields[field] }
          newObj[''] = ''
          fields[field] = newObj
      }
    }, { default: () => 'AddItem' })
  ])
}
