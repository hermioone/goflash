import { getList, put, add, deleteItem } from '@/services/api/banner';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns, ProDescriptionsItemProps } from '@ant-design/pro-components';
import {
  FooterToolbar,
  PageContainer,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import { Button, Drawer, Input, message, Popconfirm } from 'antd';
import React, { useRef, useState } from 'react';
import { FormattedMessage, useIntl } from '@umijs/max';
import type { FormValueType } from './components/UpdateForm';
import UpdateForm from './components/UpdateForm';
import CreateForm from './components/CreateForm';
// import Export from '@/components/export';

// {
//   "name": "string",
//   "link": "string",
//   "discountInfo": "string",
//   "image": "string",
//   "store": "string",
//   "customOrder": 0
// }

/**
 * @en-US Add node
 * @zh-CN 添加节点
 * @param fields
 */
const handleAdd = async (fields: API.RuleListItem) => {
  const hide = message.loading('正在添加');
  try {
    const res = await add({ ...fields });
    if (!res.id) {
      hide();
      message.error(res.message);
      return false;
    } else {
      hide();
      message.success('Added successfully');
      return true;
    }
  } catch (error) {
    hide();
    message.error('Adding failed, please try again!');
    return false;
  }
};

/**
 * @en-US Update node
 * @zh-CN 更新节点
 *
 * @param fields
 */
const handleUpdate = async (fields: any) => {
  const hide = message.loading('Configuring');
  try {
    await put({
      ...fields,
      image: fields.image.id,
    });
    hide();
    message.success('Configuration is successful');
    return true;
  } catch (error) {
    hide();
    message.error('Configuration failed, please try again!');
    return false;
  }
};

/**
 *  Delete node
 * @zh-CN 删除节点
 *
 * @param selectedRows
 */
const handleRemove = async (selectedRows) => {
  const hide = message.loading('deleting brand item');
  if (!selectedRows) return true;
  console.log(selectedRows.id, 'selectedRows.id');
  try {
    await deleteItem({
      items: [selectedRows.id],
    });
    hide();
    message.success('Deleted successfully and will refresh soon');
    return true;
  } catch (error) {
    hide();
    message.error('Delete failed, please try again');
    return false;
  }
};

const TableList: React.FC = () => {
  /**
   * @en-US Pop-up window of new window
   * @zh-CN 新建窗口的弹窗
   *  */
  const [createModalVisible, handleModalVisible] = useState<boolean>(false);
  /**
   * @en-US The pop-up window of the distribution update window
   * @zh-CN 分布更新窗口的弹窗
   * */
  const [updateModalVisible, handleUpdateModalVisible] = useState<boolean>(false);

  const [showDetail, setShowDetail] = useState<boolean>(false);

  const actionRef = useRef<ActionType>();
  const [currentRow, setCurrentRow] = useState<API.RuleListItem>();
  const [selectedRowsState, setSelectedRows] = useState<API.RuleListItem[]>([]);

  /**
   * @en-US International configuration
   * @zh-CN 国际化配置
   * */
  const intl = useIntl();

  const renderRemoveUser = (text: string) => (
    <Popconfirm
      onConfirm={() => {
        handleRemove(currentRow);
      }}
      key="popconfirm"
      title={`confirm to${text}?`}
      okText="confirm"
      cancelText="cancel"
    >
      <a>{text}</a>
    </Popconfirm>
  );

  const columns: ProColumns<API.RuleListItem>[] = [
    {
      title: <FormattedMessage id="banner name" defaultMessage="banner name" />,
      dataIndex: 'name',
      valueType: 'textarea',
    },
    {
      title: 'store',
      dataIndex: 'post',
      hideInSearch: true,
      render: (dom: any, entity: any) => {
        console.log(dom, entity, 'entity');
        // if (!dom) return;
        return <div>{entity.store?.name}</div>;
      },
    },
    {
      title: <FormattedMessage id="discountInfo" defaultMessage="discountInfo" />,
      dataIndex: 'discountInfo',
      valueType: 'textarea',
    },
    {
      title: <FormattedMessage id="customOrder" defaultMessage="customOrder" />,
      dataIndex: 'customOrder',
      valueType: 'textarea',
      sorter: true,
    },
    {
      title: '查看',
      dataIndex: 'post',
      hideInSearch: true,
      render: (dom: any, entity: any) => {
        console.log(entity, 'entity');
        // if (!dom) return;
        return (
          <a href={entity?.link} target="_self">
            查看
          </a>
        );
      },
    },
    // {
    //   title: <FormattedMessage id="pages.searchTable.titleStatus" defaultMessage="Status" />,
    //   dataIndex: 'status',
    //   search: false,
    //   hideInForm: true,
    //   valueEnum: {
    //     0: {
    //       text: <FormattedMessage id="pages.searchTable.nameStatus.close" defaultMessage="close" />,
    //       status: 'close',
    //     },
    //     1: {
    //       text: (
    //         <FormattedMessage
    //           id="pages.searchTable.nameStatus.Published"
    //           defaultMessage="Published"
    //         />
    //       ),
    //       status: 'Open',
    //     },
    //   },
    // },
    // {
    //   title: <FormattedMessage id="pages.searchTable.updatedAt" defaultMessage="updatedAt" />,
    //   search: false,
    //   sorter: true,
    //   dataIndex: 'updatedAt',
    //   valueType: 'dateTime',
    //   renderFormItem: (item, { defaultRender, ...rest }, form) => {
    //     const status = form.getFieldValue('status');
    //     if (`${status}` === '0') {
    //       return false;
    //     }
    //     if (`${status}` === '3') {
    //       return (
    //         <Input
    //           {...rest}
    //           placeholder={intl.formatMessage({
    //             id: 'pages.searchTable.exception',
    //             defaultMessage: 'Please enter the reason for the exception!',
    //           })}
    //         />
    //       );
    //     }
    //     return defaultRender(item);
    //   },
    // },
    {
      title: <FormattedMessage id="banner图" defaultMessage="banner图(需配置透明底的图)" />,
      dataIndex: 'image',
      render: (dom: any, entity) => {
        // const res = getImageUrl(dom.id, dom.ext);
        return [
          <div
            onClick={() => {
              console.log(entity);
            }}
          >
            <img
              src={`${SITE_URL}/api/medias/images/${dom.id}${dom.ext}`}
              alt="img"
              style={{ width: 100, height: 100 }}
            />
          </div>,
        ];
      },
      search: false,
    },
    {
      search: false,
      title: <FormattedMessage id="pages.searchTable.titleOption" defaultMessage="Operating" />,
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => {
        const node = renderRemoveUser('delete');
        return [
          <a
            key="config"
            onClick={() => {
              handleUpdateModalVisible(true);
              setCurrentRow(record);
            }}
          >
            <FormattedMessage id="pages.searchTable.config" defaultMessage="Configuration" />
          </a>,
          <a
            key="delete"
            onClick={() => {
              setCurrentRow(record);
            }}
          >
            {node}
          </a>,
        ];
      },
    },
  ];

  return (
    <PageContainer>
      <ProTable<API.RuleListItem, API.PageParams>
        actionRef={actionRef}
        rowKey="key"
        search={false}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              handleModalVisible(true);
            }}
          >
            <PlusOutlined /> <FormattedMessage id="pages.searchTable.new" defaultMessage="New" />
          </Button>,
        ]}
        request={async (params, sort, filter) => {
          params.page = params.current;
          const result = await getList({ ...params, sort, filter });
          return {
            data: result.items,
            success: true,
            total: result.meta.totalItems,
          };
        }}
        pagination={{
          pageSize: 10,
        }}
        columns={columns}
        // rowSelection={{
        //   onChange: (_, selectedRows) => {
        //     setSelectedRows(selectedRows);
        //   },
        // }}
      />
      {selectedRowsState?.length > 0 && (
        <FooterToolbar
          extra={
            <div>
              <FormattedMessage id="pages.searchTable.chosen" defaultMessage="Chosen" />{' '}
              <a style={{ fontWeight: 600 }}>{selectedRowsState.length}</a>{' '}
              <FormattedMessage id="pages.searchTable.item" defaultMessage="项" />
              &nbsp;&nbsp;
              <span>
                <FormattedMessage
                  id="pages.searchTable.totalServiceCalls"
                  defaultMessage="Total number of service calls"
                />{' '}
                {selectedRowsState.reduce((pre, item) => pre + item.callNo!, 0)}{' '}
                <FormattedMessage id="pages.searchTable.tenThousand" defaultMessage="万" />
              </span>
            </div>
          }
        >
          <Button
            onClick={async () => {
              await handleRemove(selectedRowsState);
              // setSelectedRows([]);
              actionRef.current?.reloadAndRest?.();
            }}
          >
            <FormattedMessage
              id="pages.searchTable.batchDeletion"
              defaultMessage="Batch deletion"
            />
          </Button>
          <Button type="primary">
            <FormattedMessage
              id="pages.searchTable.batchApproval"
              defaultMessage="Batch approval"
            />
          </Button>
        </FooterToolbar>
      )}
      {/* <ModalForm
        title={intl.formatMessage({
          id: 'pages.searchTable.createForm.newRule',
          defaultMessage: 'New rule',
        })}
        width="400px"
        open={createModalVisible}
        onVisibleChange={handleModalVisible}
        onFinish={async (value) => {
          const success = await handleAdd(value as API.RuleListItem);
          if (success) {
            handleModalVisible(false);
            if (actionRef.current) {
              actionRef.current.reload();
            }
          }
        }}
      >
        <ProFormText
          rules={[
            {
              required: true,
              message: (
                <FormattedMessage
                  id="pages.searchTable.ruleName"
                  defaultMessage="Rule name is required"
                />
              ),
            },
          ]}
          width="md"
          name="name"
        />
        <ProFormTextArea width="md" name="desc" />
      </ModalForm> */}
      <CreateForm
        updateModalVisible={createModalVisible}
        onSubmit={async (value) => {
          const success = await handleAdd(value as API.RuleListItem);
          if (success) {
            handleModalVisible(false);
            if (actionRef.current) {
              actionRef.current.reload();
            }
          }
        }}
        onCancel={() => {
          handleModalVisible(false);
          if (!showDetail) {
            setCurrentRow(undefined);
          }
        }}
      />
      <UpdateForm
        onSubmit={async (value) => {
          console.log(value, 'edit banner value');
          const success = await handleUpdate({ id: currentRow.id, ...value });
          if (success) {
            handleUpdateModalVisible(false);
            setCurrentRow(undefined);
            if (actionRef.current) {
              actionRef.current.reload();
            }
          }
        }}
        onCancel={() => {
          handleUpdateModalVisible(false);
          if (!showDetail) {
            setCurrentRow(undefined);
          }
        }}
        updateModalVisible={updateModalVisible}
        values={currentRow || {}}
      />

      <Drawer
        width={600}
        open={showDetail}
        onClose={() => {
          setCurrentRow(undefined);
          setShowDetail(false);
        }}
        closable={false}
      >
        {currentRow?.name && (
          <ProDescriptions<API.RuleListItem>
            column={2}
            title={currentRow?.name}
            request={async () => ({
              data: currentRow || {},
            })}
            params={{
              id: currentRow?.name,
            }}
            columns={columns as ProDescriptionsItemProps<API.RuleListItem>[]}
          />
        )}
      </Drawer>
    </PageContainer>
  );
};

export default TableList;
