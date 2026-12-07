import { ProFormSelect, ProFormText, ModalForm, ProForm } from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { useIntl } from '@umijs/max';
import { Form } from 'antd';
import { LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import { uploadMedia, getMedia } from '@/services/api/file';
import { Upload } from 'antd';
import { Button, Input } from 'antd';
import { MinusCircleOutlined } from '@ant-design/icons';
export type FormValueType = {
  target?: string;
  template?: string;
  type?: string;
  time?: string;
  frequency?: string;
} & Partial<API.RuleListItem>;

export type UpdateFormProps = {
  onCancel: (flag?: boolean, formVals?: FormValueType) => void;
  onSubmit: (values: FormValueType) => Promise<void>;
  updateModalVisible: boolean;
  values: any;
};
interface RecordType {
  key: string;
  title: string;
  description: string;
}

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const intl = useIntl();
  const { updateModalVisible, children, onCancel, values } = props;
  const [form] = Form.useForm<{ name: string; company: string }>();
  const [imageUrl, setImageUrl] = useState<string>();
  const [logoId, setLogoId] = useState();
  const [loading, setLoading] = useState(false);

  const [backgroundUrl, setBackgroundUrl] = useState<string>();
  const [backgroundId, setBackgroundId] = useState();
  const [initValue, setInitValue] = useState<any>(values);
  useEffect(() => {
    if (values?.logo) {
      setImageUrl(`${SITE_URL}/api/medias/images/` + values.logo.id + values.logo.ext);
      setBackgroundUrl(
        `${SITE_URL}/api/medias/images/` +
          values.background.id +
          values.background.ext,
      );
    }
    if (values.url) {
      setInitValue({ ...values, url: JSON.parse(values.url) });
    } else {
      setInitValue(values);
    }
  }, [values]);
  const uploadButton = (
    <div>
      {loading ? <LoadingOutlined /> : <PlusOutlined />}
      <div style={{ marginTop: 8 }}>Upload</div>
    </div>
  );
  useEffect(() => {
    // useEffect(()=>{
    form.setFieldsValue({ ...initValue });
    // },[editInitValues])
    console.log(initValue, 'initValue');
  }, [initValue]);
  const formItemLayout = {
    labelCol: {
      xs: { span: 24 },
      sm: { span: 4 },
    },
    wrapperCol: {
      xs: { span: 24 },
      sm: { span: 20 },
    },
  };

  const formItemLayoutWithOutLabel = {
    wrapperCol: {
      xs: { span: 24, offset: 0 },
      sm: { span: 20, offset: 4 },
    },
  };
  if (!updateModalVisible) {
    return null;
  }
  return (
    <ModalForm<{
      name: string;
      company: string;
    }>
      title="Edit Store"
      form={form}
      initialValues={values}
      open={updateModalVisible}
      autoFocusFirstInput
      trigger={<>{children}</>}
      modalProps={{
        destroyOnClose: true,
        onCancel: () => {
          onCancel();
        },
      }}
      submitTimeout={2000}
      onFinish={(value) => {
        console.log(value, 'value');
        return props.onSubmit({
          ...value,
          url: JSON.stringify(value.url),
          logo: logoId,
          background: backgroundId,
        });
      }}
    >
      <ProForm.Group>
        <ProFormText width="md" name="name" label="name" tooltip="name" placeholder="Title" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText
          width="md"
          name="script"
          label="script"
          tooltip="script"
          placeholder="script"
        />
      </ProForm.Group>
      <ProForm.Group style={{ width: '400px' }}>
        <Form.List
          name="url"
          rules={[
            {
              validator: async (_, names) => {
                if (!names || names.length < 1) {
                  return Promise.reject(new Error('At least 1 url'));
                }
              },
            },
          ]}
        >
          {(fields, { add, remove }, { errors }) => (
            <>
              {fields.map((field, index) => (
                <Form.Item
                  {...(index === 0 ? formItemLayout : formItemLayoutWithOutLabel)}
                  label={index === 0 ? 'URL' : ''}
                  required={false}
                  key={field.key}
                >
                  <Form.Item
                    {...field}
                    validateTrigger={['onChange', 'onBlur']}
                    rules={[
                      {
                        required: true,
                        whitespace: true,
                        message: 'Please input url or delete this field.',
                      },
                    ]}
                    noStyle
                  >
                    <Input placeholder="url" style={{ width: '90%' }} />
                  </Form.Item>
                  {fields.length > 1 ? (
                    <MinusCircleOutlined
                      className="dynamic-delete-button"
                      onClick={() => remove(field.name)}
                    />
                  ) : null}
                </Form.Item>
              ))}
              <Form.Item>
                <Button
                  type="dashed"
                  onClick={() => add()}
                  style={{ width: '100%' }}
                  icon={<PlusOutlined />}
                >
                  Add field
                </Button>
                <Form.ErrorList errors={errors} />
              </Form.Item>
            </>
          )}
        </Form.List>
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText
          width="md"
          name="allianceName"
          label="allianceName"
          tooltip="allianceName"
          placeholder="allianceName"
        />
      </ProForm.Group>
      {/* <ProForm.Group>
        <ProFormText
          width="md"
          name="imageUrl"
          label="imageUrl"
          tooltip="imageUrl"
          placeholder="imageUrl"
        />
      </ProForm.Group> */}
      <ProForm.Group>
        <ProFormText
          width="md"
          name="cashbackSetting"
          label="cashbackSetting"
          tooltip="cashbackSetting"
          placeholder="cashbackSetting"
        />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText
          width="md"
          name="country"
          label="country"
          tooltip="country"
          placeholder="country"
        />
      </ProForm.Group>
      <ProForm.Group title="logo">
        <Upload
          name="logo"
          listType="picture-card"
          headers={{
            token: localStorage.getItem('token'),
          }}
          className="avatar-uploader"
          showUploadList={false}
          onChange={async (info) => {
            // 设置图片 URL
            console.log(info);
            if (info.file.status === 'done') {
              // 设置图片 URL
              // const res = await getMedia(info.file.response.id, info.file.response.ext)
              // console.log(res, "res")
              setLogoId(info.file.response.id);
              setImageUrl(
                `${SITE_URL}/api/medias/images/` +
                  info.file.response.id +
                  info.file.response.ext,
              );
            }

            // setImageUrl(data);
          }}
          customRequest={async ({ file, onSuccess }) => {
            console.log(file, 'file');
            const formData = new FormData();
            formData.append('image', file);
            const { data } = await uploadMedia(formData);
            onSuccess({ id: data.id, ext: data.ext });
            // TODO: 上传文件的代码
          }}
        >
          {imageUrl ? <img src={imageUrl} alt="avatar" style={{ width: '100%' }} /> : uploadButton}
        </Upload>
      </ProForm.Group>
      <ProForm.Group title="background">
        <Upload
          name="background"
          listType="picture-card"
          headers={{
            token: localStorage.getItem('token'),
          }}
          className="avatar-uploader"
          showUploadList={false}
          onChange={async (info) => {
            // 设置图片 URL
            console.log(info);
            if (info.file.status === 'done') {
              // 设置图片 URL
              // const res = await getMedia(info.file.response.id, info.file.response.ext)
              // console.log(res, "res")
              setBackgroundId(info.file.response.id);
              setBackgroundUrl(
                `${SITE_URL}/api/medias/images/` +
                  info.file.response.id +
                  info.file.response.ext,
              );
            }

            // setImageUrl(data);
          }}
          customRequest={async ({ file, onSuccess }) => {
            console.log(file, 'file');
            const formData = new FormData();
            formData.append('image', file);
            const { data } = await uploadMedia(formData);
            onSuccess({ id: data.id, ext: data.ext });
            // TODO: 上传文件的代码
          }}
        >
          {backgroundUrl ? (
            <img src={backgroundUrl} alt="avatar" style={{ width: '100%' }} />
          ) : (
            uploadButton
          )}
        </Upload>
      </ProForm.Group>
      {/* <ProForm.Group>
        <ProFormSelect
          request={async () => [
            {
              value: 0,
              label: 'close',
            },
            {
              value: 1,
              label: 'open',
            },
          ]}
          width="xs"
          name="status"
          label="status"
        />
      </ProForm.Group> */}
    </ModalForm>
  );
};

export default UpdateForm;
