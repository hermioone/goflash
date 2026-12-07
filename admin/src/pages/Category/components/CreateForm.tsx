import { ProFormSelect, ProFormText, ModalForm, ProForm } from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { Form } from 'antd';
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
      title="Create Category"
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
        return props.onSubmit({ ...data, icon: 'icon' });
      }}
    >
      <ProForm.Group>
        <ProFormText width="md" name="name" label="name" tooltip="name" placeholder="Title" />
      </ProForm.Group>
      {/* <ProForm.Group>
        <ProFormText width="md" name="icon" label="icon" tooltip="icon" placeholder="icon" />
      </ProForm.Group> */}
      <ProForm.Group>
        <ProFormText
          width="md"
          name="customOrder"
          label="customOrder"
          tooltip="customOrder"
          placeholder="customOrder"
        />
      </ProForm.Group>
    </ModalForm>
  );
};

export default UpdateForm;
