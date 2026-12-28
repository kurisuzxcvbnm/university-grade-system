<template>
  <div ref="el" class="chart-box"></div>
</template>

<script setup>
import { onMounted, onUnmounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({ option: { type: Object, required: true } })
const el = ref()
let chart = null

function render() {
  if (!el.value) return
  if (!chart) chart = echarts.init(el.value)
  chart.setOption(props.option, true)
}
function resize() { chart && chart.resize() }

onMounted(() => { render(); window.addEventListener('resize', resize) })
onUnmounted(() => { chart && chart.dispose(); window.removeEventListener('resize', resize) })
watch(() => props.option, render, { deep: true })
</script>
