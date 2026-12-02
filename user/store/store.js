import Vue from 'vue'
import Vuex from 'vuex'
Vue.use(Vuex)

const store = new Vuex.Store({
	state: {
		tagNum: 0,
	},
	mutations: {
		setParam(state, value) {
			state.tagNum = value;
		},
	},
	actions: {
		setParamAction({
			commit
		}, value) {
			commit('setParam', value);
		},
	},
	getters: {
		param: state => state.tagNum,
	},
});
export default store