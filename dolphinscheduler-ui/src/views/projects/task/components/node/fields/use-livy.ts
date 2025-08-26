/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
import { useI18n } from 'vue-i18n'
import { useCustomParams, useResources } from '.'
import type { IJsonItem } from '../types'
import { watch, computed, ref, onMounted,ComputedRef,Ref } from 'vue'

export function useLivy(model: { [field: string]: any }): IJsonItem[] {
  const { t } = useI18n()
  const sqlSpan = computed(() => (model.sparkType === 'sql' ? 24 : 0))
  const sparkSpan = computed(() => (model.sparkType === 'spark' ? 24 : 0))
  const pySpan = computed(() => (model.sparkType === 'pyspark' ? 24 : 0))
  const confSpan = computed(() => (model.sparkType != 'pyspark' ? 24 : 0))


  return [
  {
    type: 'select',
    field: 'sparkType',
    span: 24,
    name: 'sparkType',
    options: TASK_TYPES,
    props: {
      filterable: true,
      tag: true
    }
  },
  {
    type: 'input',
    field: 'livyUri',
    name: 'livyUri',
    validate: {
      trigger: ['input', 'trigger'],
      required: true,
      message: t('project.node.script_tips')
    }
  },
  {
   type: 'editor',
   field: 'sparkSql',
   name: t('sparkSql'),
   span: sqlSpan,
   props: {
     language: 'sql'
    }
  },
  {
    type: 'input',
    field: 'sparkMainJar',
    name: t('sparkMainJar'),
    span: sparkSpan,
    props: {
      placeholder: t('main_jar_path')
    },
    validate: {
      trigger: ['input', 'trigger'],
      required: true,
      message: t('project.node.script_tips')
    }
  },
  {
    type: 'input',
    field: 'sparkMainClass',
    name: t('sparkMainClass'),
    span: sparkSpan,
    props: {
      placeholder: t('mainClass Name')
    },
    validate: {
      trigger: ['input', 'trigger'],
      required: true,
      message: t('project.node.script_tips')
    }
  },
  {
    type: 'list',
    field: 'jars',
    name: 'jars',
    span: sparkSpan
  },
  {
    type: 'list',
    field: 'sparkArgs',
    name: 'sparkArgs',
    span: sparkSpan
  },
  {
    type: 'key-value',
    field: 'conf',
    name: 'conf',
    span: confSpan
  },
  {
     type: 'editor',
     field: 'PythonCode',
     name: t('python_code'),
     span: pySpan,
     props: {
       language: 'python'
     }
  },

//    useResources(),
    ...useCustomParams({ model, field: 'localParams', isSimple: false })
  ]
}

const TASK_TYPES = [
  {
    label: 'spark_sql',
    value: 'sql'
  },
  {
    label: 'spark',
    value: 'spark'
  },
  {
    label: 'pyspark',
    value: 'pyspark'
  }
]
