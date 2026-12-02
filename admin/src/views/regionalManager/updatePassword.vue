<template>
  <div class="nf-form-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">账号安全</span>
      <h2 class="nf-page-hero__title">修改密码</h2>
      <p class="nf-page-hero__desc">修改当前登录账号密码，请输入原密码并设置新密码，提交后需重新登录</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-lock"></i>
        <span>密码信息</span>
      </div>
      <div class="nf-form-stack">
        <div class="nf-form-field">
          <span class="nf-form-field__label">原密码</span>
          <el-input
            v-model="password"
            type="password"
            class="nf-form-input"
            placeholder="请输入原密码"
            @keyup.enter.native="releasNoticeTo()"
          ></el-input>
        </div>
        <div class="nf-form-field">
          <span class="nf-form-field__label">新密码</span>
          <el-input
            v-model="newPassword"
            type="password"
            class="nf-form-input"
            placeholder="请输入新密码"
            @keyup.enter.native="releasNoticeTo()"
          ></el-input>
        </div>
        <div class="nf-form-field">
          <span class="nf-form-field__label">确认密码</span>
          <el-input
            v-model="qurrenPassword"
            type="password"
            class="nf-form-input"
            placeholder="请输入确认密码"
            @keyup.enter.native="releasNoticeTo()"
          ></el-input>
        </div>
      </div>
    </div>

    <div class="nf-form-actions">
      <el-button
        type="primary"
        @click="releasNoticeTo()"
        :disabled="!isAuth('updatePasswordRm:update')"
      >确 定</el-button>
    </div>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        password:'',
		newPassword:'',
		qurrenPassword:'',
      }
    },
    methods: {

      //添加会员配置
      releasNoticeTo() {

        if (this.password == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入原密码',
            type: 'warning'
          });
          return
        }

        if (this.newPassword == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入新密码',
            type: 'warning'
          });
          return
        }
		if(this.qurrenPassword==''){
			this.$notify({
			  title: '提示',
			  duration: 1800,
			  message: '请输入确认密码',
			  type: 'warning'
			});
			return
		}else{
			if (this.newPassword != this.qurrenPassword) {
			  this.$notify({
			    title: '提示',
			    duration: 1800,
			    message: '新密码与确认密码不一致，请重新输入',
			    type: 'warning'
			  });
			  return
			}
		}

        this.$http({
          url: this.$http.adornUrl('sys/user/password'),
          method: 'post',
          data: this.$http.adornData({
            'password': this.password,
            'newPassword': this.newPassword
          })
        }).then(({
          data
        }) => {
          if(data.code==0){
			  var that  = this
			  that.$message({
			    message: '操作成功',
			    type: 'success',
			    duration: 1500,
			    onClose: () => {
			      that.password = ''
			      that.newPassword = ''
				  that.qurrenPassword = ''
			    }
			  })
		  }else{
			  this.$message({
			    message: data.msg,
			    type: 'warning',
			    duration: 1500,
			    onClose: () => {
			    }
			  })
		  }

        })
      },

    },
    mounted() {
    }
  }
</script>

<style scoped>
  .nf-form-page {
    min-width: 0;
    padding-bottom: 16px;
  }

  .nf-form-stack {
    display: flex;
    flex-direction: column;
    gap: 16px;
    max-width: 480px;
  }

  .nf-form-field {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
  }

  .nf-form-field__label {
    font-size: 13px;
    color: var(--nf-text-regular, #606266);
    line-height: 1.4;
  }

  .nf-form-input {
    width: 100%;
  }

  .nf-form-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-top: 12px;
    padding: 16px;
    background: var(--nf-card-bg, #fff);
    border: 1px solid var(--nf-border, #E8EAED);
    border-radius: 8px;
    box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, .06));
  }

  .nf-form-actions .el-button + .el-button {
    margin-left: 0 !important;
  }
</style>
