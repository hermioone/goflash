import { getDealsList, updateDealsList, addDealsList, deleteDealsList } from '@/services/api/deals';
import { getList } from '@/services/api/order';
import { getList as getBrandList } from '@/services/api/brand';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns, ProDescriptionsItemProps } from '@ant-design/pro-components';
import {
  FooterToolbar,
  PageContainer,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import { Button, Drawer, Input, message, Popconfirm, Tag } from 'antd';
import React, { useRef, useState } from 'react';
import { FormattedMessage, useIntl } from '@umijs/max';
import Export from '@/components/export';
import { SyncOutlined } from '@ant-design/icons';
import { getStoreList } from '@/services/api/store';
// import type { FormValueType } from './components/UpdateForm';
// import UpdateForm from './components/UpdateForm';
// import CreateForm from './components/CreateForm';

/**
 * @en-US Add node
 * @zh-CN 添加节点
 * @param fields
 */
const handleAdd = async (fields: API.RuleListItem) => {
  const hide = message.loading('正在添加');
  try {
    const res = await addDealsList({ ...fields });
    if (res.message.indexOf('成功') < 0) {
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
const handleUpdate = async (fields: FormValueType) => {
  const hide = message.loading('Configuring');
  try {
    await updateDealsList({
      ...fields,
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
  const hide = message.loading('deleting deal item');
  if (!selectedRows) return true;
  try {
    await deleteDealsList([selectedRows.id]);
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

  const storeRequest = async () => {
    const stores = await getStoreList({ limit: 1000 });
    return stores.items.map((v) => ({
      label: v.name,
      value: v.id,
    }));
  };

  const brandRequest = async () => {
    const brands = await getBrandList({ limit: 1000 });
    console.log('brands');
    console.log(brands);
    return brands.items.map((v) => ({
      label: v.name,
      value: v.id,
    }));
  };

  const columns: ProColumns[] = [
    {
      title: <FormattedMessage id="order#" defaultMessage="order#" />,
      dataIndex: 'id',
      valueType: 'textarea',
      search: false,
    },
    {
      title: <FormattedMessage id="SKU" defaultMessage="SKU" />,
      dataIndex: 'SKU',
      valueType: 'textarea',
      search: false,
    },
    {
      title: <FormattedMessage id="User" defaultMessage="User" />,
      dataIndex: 'User',
      valueType: 'textarea',
      search: false,
      render: (_, record) => {
        console.log(record);
        // const node = renderRemoveUser('delete');
        if (record.user) {
          return <div>{record.user.username}</div>;
        }
        return <div>-</div>;
      },
    },
    {
      title: <FormattedMessage id="numerical" defaultMessage="numerical" />,
      dataIndex: 'numerical',
      valueType: 'textarea',
      search: false,
    },
    {
      title: <FormattedMessage id="store" defaultMessage="store" />,
      dataIndex: 'store',
      search: true,
      valueType: 'select',
      request: storeRequest,
      render: (dom: any) => <span>{dom?.props?.text?.name}</span>,
    },
    {
      title: <FormattedMessage id="brand" defaultMessage="brand" />,
      dataIndex: 'brand',
      valueType: 'select',
      request: brandRequest,
      search: true,
      render: (dom: any) => <span>{dom?.props?.text?.name}</span>,
    },
    {
      title: <FormattedMessage id="Date" defaultMessage="Date" />,
      sorter: true,
      dataIndex: 'createdAt',
      valueType: 'dateTime',
      search: false,
      renderFormItem: (item, { defaultRender, ...rest }, form) => {
        const status = form.getFieldValue('status');
        if (`${status}` === '0') {
          return false;
        }
        if (`${status}` === '3') {
          return (
            <Input
              {...rest}
              placeholder={intl.formatMessage({
                id: 'pages.searchTable.exception',
                defaultMessage: 'Please enter the reason for the exception!',
              })}
            />
          );
        }
        return defaultRender(item);
      },
    },
    {
      title: <FormattedMessage id="Order$" defaultMessage="Order$" />,
      dataIndex: 'amount',
      valueType: 'textarea',
      search: false,
      render(dom, entity, index, action, schema) {
        return <div>${entity.amount}</div>;
      },
    },
    {
      title: <FormattedMessage id="UserComm$" defaultMessage="UserComm$" />,
      dataIndex: 'amount',
      valueType: 'textarea',
      search: false,
      render(dom, entity, index, action, schema) {
        return <div>${entity.amount / 2}</div>;
      },
    },
    {
      title: <FormattedMessage id="Comm$" defaultMessage="Comm$" />,
      dataIndex: 'amount',
      valueType: 'textarea',
      search: false,
      render(dom, entity, index, action, schema) {
        return <div>${entity.amount / 2}</div>;
      },
    },
    {
      title: <FormattedMessage id="status" defaultMessage="Status" />,
      dataIndex: 'status',
      search: false,
      hideInForm: true,
      render: (_, record) => {
        return (
          <div>
            {record.status ? (
              <Tag color="success" className="cursor-pointer">
                Finished
              </Tag>
            ) : (
              <Tag color="processing" className="cursor-pointer">
                Pending
              </Tag>
            )}
          </div>
        );
      },
    },
    // {
    //   title: <FormattedMessage id="pages.searchTable.titleOption" defaultMessage="Operating" />,
    //   dataIndex: 'option',
    //   valueType: 'option',
    //   search: false,
    //   render: (_, record) => {
    //     console.log(record);
    //     // const node = renderRemoveUser('delete');
    //     if (record.status === 0) {
    //     return <Tag color="error" className='cursor-pointer'>Reject</Tag>
    //   } return (
    //     <div>-</div>
    //   )}
    //   ,
    // },
    // {
    //   title: <FormattedMessage id="pages.searchTable.titleOption" defaultMessage="Operating" />,
    //   dataIndex: 'option',
    //   valueType: 'option',
    //   render: (_, record) => {
    //     const node = renderRemoveUser('delete');
    //     return [
    //       <a
    //         key="config"
    //         onClick={() => {
    //           handleUpdateModalVisible(true);
    //           setCurrentRow(record);
    //         }}
    //       >
    //         <FormattedMessage id="pages.searchTable.config" defaultMessage="Configuration" />
    //       </a>,
    //       <a
    //         key="delete"
    //         onClick={() => {
    //           setCurrentRow(record);
    //         }}
    //       >
    //         {node}
    //       </a>,
    //     ];
    //   },
    // },
  ];
  // 函数 随机获取2,1或者0
  const getRandom = () => {
    return Math.floor(Math.random() * 3);
  };
  return (
    <PageContainer>
      <ProTable<API.RuleListItem, API.PageParams>
        headerTitle={<Export></Export>}
        actionRef={actionRef}
        rowKey="key"
        search={{ filterType: 'query' }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              handleModalVisible(true);
            }}
          >
            <FormattedMessage id="async Order" defaultMessage="async Order" />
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
              setSelectedRows([]);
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
