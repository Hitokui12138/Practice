
<template>
  <!-- 表示 HelloWorld.vue -->
  <!-- <HelloWorld /> -->

   <div>
    姓名： <input type="text" v-model="userName" />{{ userName }}<br />
    薪水： <input type="number" v-model="salary" />{{ salary }}<br />
    <button @click="add">提交</button>
   </div>
</template>

<script setup lang="ts">
// import HelloWorld from './components/HelloWorld.vue'
// 绑定数据 script setup + TS
import { ref } from 'vue'
const userName = ref('张三')
const salary = ref(15000)

// 直接定义方法，模板可以直接调用
function add() {
  salary.value++
}
</script>

<style scoped>
</style>