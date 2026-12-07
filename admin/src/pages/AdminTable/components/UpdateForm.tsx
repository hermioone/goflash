import {
  ProFormSelect,
  ProFormText,
  ModalForm,
  ProForm,
  ProFormUploadButton,
} from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { useIntl } from '@umijs/max';
import { Form } from 'antd';
import { Upload } from 'antd';
import { getCategoryList } from '@/services/api/category';
import { getStoreList } from '@/services/api/store';
import type { RcFile, UploadFile, UploadProps } from 'antd/es/upload/interface';
import { LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import type { UploadChangeParam } from 'antd/es/upload';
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
  const mockData: RecordType[] = Array.from({ length: 20 }).map((_, i) => ({
    key: i.toString(),
    title: `content${i + 1}`,
    description: `description of content${i + 1}`,
  }));
  console.log(props, 'props');
  const { updateModalVisible, children, values, onCancel } = props;
  console.log(values.imageUrl, 'values');
  const [form] = Form.useForm();
  // useEffect(() => {
  //   form.setFieldsValue({
  //     ...values,
  //   });
  // }, [values]);
  const [loading, setLoading] = useState(false);
  const getBase64 = (img: RcFile, callback: (url: string) => void) => {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result as string));
    reader.readAsDataURL(img);
  };
  const [imageUrl, setImageUrl] = useState<string>(values.imageUrl);
  useEffect(() => {
    setImageUrl(values.imageUrl);
  }, [values.imageUrl]);
  console.log(imageUrl, 'imageUrl');
  const handleChange: UploadProps['onChange'] = (info: UploadChangeParam<UploadFile>) => {
    console.log(info, 'info');
    if (info.file.status === 'uploading') {
      setLoading(true);
      return;
    }
    if (info.file.status === 'done') {
      // Get this url from response in real world.
      setImageUrl(info.file.response.result.url);
      getBase64(info.file.originFileObj as RcFile, () => {
        setLoading(false);
      });
    }
  };
  const uploadButton = (
    <div>
      {loading ? <LoadingOutlined /> : <PlusOutlined />}
      <div style={{ marginTop: 8 }}>Upload</div>
    </div>
  );
  if (!updateModalVisible) {
    return null;
  }
  return (
    <ModalForm
      title="Edit Admin"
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
      onFinish={(data: any) => {
        return props.onSubmit({ imageUrl: imageUrl, ...data });
      }}
    >
      <ProForm.Group>
        <ProFormText
          width="md"
          name="username"
          label="username"
          tooltip="username"
          placeholder="username"
        />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText.Password label="InputPassword" name="password" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText.Password label="InputPassword" name="confirmPassword" />
      </ProForm.Group>
      <ProForm.Group>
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
      </ProForm.Group>
    </ModalForm>
  );
};

export default UpdateForm;
