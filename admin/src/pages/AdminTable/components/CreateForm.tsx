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
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  console.log(props, 'props');
  const { updateModalVisible, children, onCancel } = props;
  const [form] = Form.useForm();
  // useEffect(() => {
  //   form.setFieldsValue({
  //     ...values,
  //   });
  // }, [values]);
  if (!updateModalVisible) {
    return null;
  }
  return (
    <ModalForm
      title="Create User"
      form={form}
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
        return props.onSubmit({ ...data });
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
        <ProFormText.Password label="password" name="password" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText.Password label="confirmPassword" name="confirmPassword" />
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
