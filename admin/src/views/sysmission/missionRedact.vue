<template>
  <div class="nf-form-page">
    <div class="nf-page-hero">
      <a href="#" class="nf-back-link" @click.prevent="prev">
        <icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
        返回
      </a>
      <span class="nf-page-hero__badge">任务管理</span>
      <h2 class="nf-page-hero__title">修改任务</h2>
      <p class="nf-page-hero__desc">编辑任务标题、分类、幸运值、标题图片与任务内容，保存后返回任务列表</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-edit-outline"></i>
        <span>基本信息</span>
      </div>
      <el-row :gutter="16" class="nf-form-row">
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">任务标题</span>
            <el-input v-model="title" class="nf-form-input" placeholder="请输入任务标题" autosize></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">任务分类</span>
            <el-select v-model="classifyId" placeholder="请选择任务分类" class="nf-form-input">
              <el-option v-for="(item,index) in artiCletypes" :key="item.index" :label="item.classifyName" :value="item.id">
              </el-option>
            </el-select>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">幸运值</span>
            <el-input v-model="luckyValue" class="nf-form-input" placeholder="请输入幸运值" type="number" autosize></el-input>
          </div>
        </el-col>
      </el-row>
      <div class="nf-upload-row">
        <span class="nf-form-field__label nf-upload-row__label">标题图片</span>
        <div class="nf-upload-box nf-upload-box--cover">
          <el-upload
            v-model="titlePicture"
            :class="{ hide: hideUpload }"
            :action="$http.adornUrlUp('alioss/upload')"
            :limit="1"
            :on-success="handleUploadSuccess"
            list-type="picture-card"
            :on-remove="handleRemove"
            :on-change="handleChange"
          >
            <img v-if="titlePicture" :src="titlePicture" class="nf-upload-preview nf-upload-preview--cover" />
            <i v-else class="el-icon-plus nf-upload-placeholder"></i>
          </el-upload>
        </div>
      </div>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-document"></i>
        <span>任务内容</span>
      </div>
      <quill-editor ref="myTextEditor" v-model="content" :options="quillOption" class="nf-quill-editor">
      </quill-editor>
    </div>

    <div class="nf-form-actions">
      <el-button @click="prev">取 消</el-button>
      <el-button type="primary" @click="artiReleass">修 改</el-button>
    </div>
  </div>
</template>

<script>
    import {
      quillEditor
    } from 'vue-quill-editor'
    import 'quill/dist/quill.core.css'
    import 'quill/dist/quill.snow.css'
    import 'quill/dist/quill.bubble.css'
    import quillConfig from '../mission/quill-config.js'
    export default {
        name: 'Tinymce',
        components: {
            quillEditor
        },
        data() {
            return {
                classifyId: '',
                title: '',
                luckyValue: '',
				titlePicture:'',
				isShow: false,
				hideUpload: false,
				limit:1,
				userId:'',
				id:'',
                hasChange: false,
                hasInit: false,
                tinymceId: 'tinymceId',
                height: 235,
                toolbar: [],
                menubar: 'file edit insert view format table',
                languageTypeList: {
                    'en': 'en',
                    'zh': 'zh_CN'
                },
				artiCletypes: [],
                content: '',
				quillOption: quillConfig,
            }
        },
        
        methods: {
			prev() {
				this.$router.push({ path: '/missionsye' })
			},
			handleChange(file, fileList){
				this.hideUpload = fileList.length >= this.limit;
			},
			handleRemove(file, fileList) {
				this.hideUpload = fileList.length >= this.limit;
			},
			handleUploadSuccess(file,fileList) {
			  this.titlePicture= file.data
			},
			artiReleass(){
				if (this.title == '') {
				    this.$notify({
				        title: '提示',
				        duration: 1800,
				        message: '请输入任务标题',
				        type: 'warning'
				    });
				    return
				}
				if (this.classifyId == '') {
				    this.$notify({
				        title: '提示',
				        duration: 1800,
				        message: '请选择任务分类',
				        type: 'warning'
				    });
				    return
				}
				if (this.luckyValue == '') {
				    this.$notify({
				        title: '提示',
				        duration: 1800,
				        message: '请选择任务幸运值',
				        type: 'warning'
				    });
				    return
				}
				if (this.content == '') {
				    this.$notify({
				        title: '提示',
				        duration: 1800,
				        message: '请选择任务内容',
				        type: 'warning'
				    });
				    return
				}
				let id = this.$route.query.id
				this.$http({
				  url: this.$http.adornUrl('helpTaskPlatform/updateHelpTaskPlatform'),
				  method: 'post',
				  data: this.$http.adornData({
					 'id':id,
				    'title':this.title,
					'state':this.state,
				    'classifyId':this.classifyId,
				    'content':this.content,
				    'luckyValue':this.luckyValue,
				    'titlePicture':this.titlePicture,
					'createTime' : this.createTime
				  })
				}).then(({data}) => {
					this.dialogFormVisible = false
				    this.$message({
				      message: '修改成功',
				      type: 'success',
				      duration: 1500,
				      onClose: () => {
				        this.$router.push({path: '/missionsye'});
				      }
				    })
				})
			},
            init() {
				let id = this.$route.query.id
				this.$http({
					url: this.$http.adornUrl('helpTaskPlatform/selectHelpTaskPlatformById'),
					method: 'get',
					params: this.$http.adornParams({
						'id':id
					})
				}).then(({data}) => {
					let returnData = data.data;
					this.title = returnData.title
					this.classifyId = returnData.classifyId
					this.title = returnData.title
					this.state = returnData.state
					this.content = returnData.content
					this.titlePicture = returnData.titlePicture
					this.luckyValue = returnData.luckyValue
					this.createTime = returnData.createTime
					if (this.titlePicture) {
						this.hideUpload = true
					}
				})
            },

			classifySelect () {
			  this.tableDataLoading = true
			  this.$http({
				url: this.$http.adornUrl('platformClassify/selectClassifyList'),
				method: 'get',
				params: this.$http.adornParams({
				})
			  }).then(({data}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.artiCletypes = returnData
			  })
			},
        },
        mounted() {
            this.init()
			this.classifySelect()
        },
       
    }
</script>

<style scoped>
  .nf-form-page {
    min-width: 0;
    padding-bottom: 16px;
  }

  .nf-back-link {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    margin-bottom: 12px;
    font-size: 14px;
    color: var(--nf-text-secondary, #909399);
    text-decoration: none;
  }

  .nf-back-link:hover {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-back-link__icon {
    width: 1.2em;
    height: 1.2em;
  }

  .nf-form-row + .nf-form-row {
    margin-top: 12px;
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

  .nf-upload-row {
    display: flex;
    align-items: flex-start;
    gap: 16px;
    margin-top: 16px;
  }

  .nf-upload-row__label {
    flex-shrink: 0;
    width: 72px;
    padding-top: 8px;
  }

  .nf-upload-box {
    width: 148px;
    height: 148px;
    background-color: #fbfdff;
    border: 1px dashed var(--nf-border, #c0ccda);
    border-radius: 6px;
    text-align: center;
    line-height: 148px;
    overflow: hidden;
  }

  .nf-upload-box--cover >>> .el-upload {
    width: 100%;
    height: 100%;
    line-height: 148px;
    border: none;
    background: transparent;
  }

  .nf-upload-box--cover >>> .el-upload-list--picture-card .el-upload-list__item {
    width: 148px;
    height: 148px;
    margin: 0;
    border: none;
  }

  .nf-upload-preview--cover {
    width: 140px;
    height: 140px;
    border-radius: 6px;
    vertical-align: middle;
    object-fit: cover;
  }

  .nf-upload-placeholder {
    font-size: 28px;
    color: #8c939d;
  }

  .nf-quill-editor {
    padding-bottom: 50px;
    height: 300px;
    margin-bottom: 0;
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

  .hide >>> .el-upload--picture-card {
    display: none;
  }
</style>
