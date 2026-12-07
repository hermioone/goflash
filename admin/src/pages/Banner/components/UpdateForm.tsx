import {
  ProFormSelect,
  ProFormText,
  ProFormDigit,
  ModalForm,
  ProForm,
} from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { useIntl } from '@umijs/max';
import { Form } from 'antd';
import { Upload } from 'antd';
import { getStoreList } from '@/services/api/store';
import { LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import { uploadMedia, getMedia } from '@/services/api/file';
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
  const [loading, setLoading] = useState(false);
  const [logoId, setLogoId] = useState();
  const [formData, setFormData] = useState(values);

  const uploadButton = (
    <div>
      {loading ? <LoadingOutlined /> : <PlusOutlined />}
      <div style={{ marginTop: 8 }}>Upload</div>
    </div>
  );
  useEffect(() => {
    if (values.id) {
      console.log(values, 'values');
      setImageUrl(
        `${SITE_URL}/api/medias/images/${values.image?.id}${values.image?.ext}`,
      );
      setFormData({});
      setFormData(values);
      form.setFieldsValue({
        ...values,
        store: values.store?.id,
      });
    }
  }, [values]);
  if (!updateModalVisible) {
    return null;
  }
  return (
    <ModalForm<{
      name: string;
      company: string;
    }>
      title="Edit Banner"
      form={form}
      initialValues={formData}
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
        console.log(value, 'bannner value');
        return props.onSubmit({
          ...value,
          image: {
            id: logoId,
          },
        });
      }}
    >
      <ProForm.Group>
        <ProFormText width="md" name="name" label="name" tooltip="name" placeholder="Title" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText width="md" name="link" label="link" tooltip="link" placeholder="link" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormDigit
          width="md"
          name="customOrder"
          label="customOrder"
          tooltip="customOrder"
          placeholder="customOrder"
        />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText
          width="md"
          name="discountInfo"
          label="discountInfo"
          tooltip="discountInfo"
          placeholder="discountInfo"
        />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormSelect
          request={async () => {
            const result = await getStoreList({
              limit: 10000,
            });
            return result.items.map((item) => {
              return {
                value: item.id,
                label: item.name,
              };
            });
          }}
          width="sm"
          name="store"
          label="Store"
        />
      </ProForm.Group>
      <ProForm.Group title="image">
        {/* <ProFormText
          width="md"
          name="imageUrl"
          label="Deals name"
          tooltip="Title"
          placeholder="Title"
        /> */}
        <Upload
          name="image"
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
            console.log(data, 'data');
            onSuccess({ id: data.id, ext: data.ext });
            // TODO: 上传文件的代码
          }}
        >
          {imageUrl ? <img src={imageUrl} alt="avatar" style={{ width: '100%' }} /> : uploadButton}
        </Upload>
      </ProForm.Group>
    </ModalForm>
  );
};

export default UpdateForm;
