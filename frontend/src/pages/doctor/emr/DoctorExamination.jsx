import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useSearchParams, useNavigate } from 'react-router-dom';
import {
  Card, Form, Input, InputNumber, Button, Select, Checkbox, 
  Table, Tag, Space, Typography, Row, Col, Divider, 
  notification, Tabs, Empty, List, Drawer, Descriptions
} from 'antd';
import {
  HeartOutlined, FileTextOutlined, MedicineBoxOutlined, 
  CheckCircleOutlined, SaveOutlined, HistoryOutlined, 
  ArrowLeftOutlined, PlusOutlined, DeleteOutlined, ExperimentOutlined, FileImageOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { useAuth } from '../../../context/AuthContext';
import { emrApi } from '../../../api/emrApi';
import { prescriptionApi } from '../../../api/prescriptionApi';
import api from '../../../services/api'; // Central api service
import { icd10Api, medicineApi } from '../../../services/masterApi';
import { queueApi } from '../../../services/queueApi';
import { labApi } from '../../../api/labApi';
import { risApi } from '../../../api/risApi';
import './DoctorExamination.css';

const { Title, Text } = Typography;
const { TabPane } = Tabs;
const { TextArea } = Input;

const DoctorExamination = () => {
  const { encounterId } = useParams();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const patientId = searchParams.get('patientId');
  const appointmentId = searchParams.get('appointmentId');
  const ticketId = searchParams.get('ticketId');

  const [form] = Form.useForm();
  
  // Patient details state
  const [patient, setPatient] = useState(null);
  const [loadingPatient, setLoadingPatient] = useState(false);

  // Encounter state
  const [activeEncounterId, setActiveEncounterId] = useState(encounterId ? parseInt(encounterId) : null);
  const [encounter, setEncounter] = useState(null);
  const [loadingEncounter, setLoadingEncounter] = useState(false);
  const [saving, setSaving] = useState(false);

  // ICD-10 search state
  const [icdSearchList, setIcdSearchList] = useState([]);
  const [icdSearching, setIcdSearching] = useState(false);

  // Diagnosis list in active encounter
  const [diagnoses, setDiagnoses] = useState([]);
  
  // Vitals state
  const [vitals, setVitals] = useState(null);
  
  // History Drawer state
  const [historyOpen, setHistoryOpen] = useState(false);
  const [patientHistory, setPatientHistory] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(false);

  // Prescription states
  const [prescriptions, setPrescriptions] = useState([]);
  const [prescriptionLoading, setPrescriptionLoading] = useState(false);
  const [medicineSearchList, setMedicineSearchList] = useState([]);
  const [medicineSearching, setMedicineSearching] = useState(false);

  // Lab Order states
  const [labOrders, setLabOrders] = useState([]);
  const [labOrdersLoading, setLabOrdersLoading] = useState(false);
  const [labCatalogList, setLabCatalogList] = useState([]);
  const [catalogSearching, setCatalogSearching] = useState(false);
  const [orderingLab, setOrderingLab] = useState(false);

  // RIS Order states
  const [risOrders, setRisOrders] = useState([]);
  const [risOrdersLoading, setRisOrdersLoading] = useState(false);
  const [risModalities, setRisModalities] = useState([]);
  const [orderingRis, setOrderingRis] = useState(false);
  const [risForm] = Form.useForm();

  // Auto calculate BMI when height or weight changes
  const height = Form.useWatch('heightCm', form);
  const weight = Form.useWatch('weightKg', form);
  const [calculatedBmi, setCalculatedBmi] = useState(null);

  useEffect(() => {
    if (height && weight && height > 0) {
      const heightM = height / 100;
      const bmi = (weight / (heightM * heightM)).toFixed(2);
      setCalculatedBmi(bmi);
      form.setFieldsValue({ bmi });
    } else {
      setCalculatedBmi(null);
      form.setFieldsValue({ bmi: undefined });
    }
  }, [height, weight, form]);

  // Fetch patient details
  const fetchPatientDetails = useCallback(async (pId) => {
    setLoadingPatient(true);
    try {
      const data = await api.get(`/patients/${pId}`);
      setPatient(data);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải bệnh nhân',
        description: 'Không thể kết nối thông tin hành chính bệnh nhân.'
      });
    } finally {
      setLoadingPatient(false);
    }
  }, []);

  // Fetch encounter details if view/edit mode
  const fetchEncounterDetails = useCallback(async (eId) => {
    setLoadingEncounter(true);
    try {
      const data = await emrApi.getEncounterById(eId);
      setEncounter(data);
      setDiagnoses(data.diagnoses || []);
      
      // Populate form
      form.setFieldsValue({
        chiefComplaint: data.chiefComplaint,
        historyOfPresentIllness: data.historyOfPresentIllness,
        pastMedicalHistory: data.pastMedicalHistory,
        diagnosisSummary: data.diagnosisSummary,
      });

      if (data.vitalSigns && data.vitalSigns.length > 0) {
        const v = data.vitalSigns[0];
        setVitals(v);
        form.setFieldsValue({
          heightCm: v.heightCm,
          weightKg: v.weightKg,
          bmi: v.bmi,
          temperature: v.temperature,
          pulse: v.pulse,
          respiratoryRate: v.respiratoryRate,
          systolicBp: v.systolicBp,
          diastolicBp: v.diastolicBp,
        });
      }

      // Fetch patient details
      fetchPatientDetails(data.patientId);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải bệnh án',
        description: 'Không thể tải chi tiết hồ sơ bệnh án.'
      });
    } finally {
      setLoadingEncounter(false);
    }
  }, [form, fetchPatientDetails]);

  // Fetch prescriptions list
  const fetchPrescriptions = useCallback(async (eId) => {
    if (!eId) return;
    setPrescriptionLoading(true);
    try {
      const data = await prescriptionApi.getPrescriptionsByEncounter(eId);
      setPrescriptions(data || []);
    } catch (err) {
      console.error('Failed to fetch prescriptions', err);
    } finally {
      setPrescriptionLoading(false);
    }
  }, []);

  // Fetch lab orders list
  const fetchLabOrders = useCallback(async (eId) => {
    if (!eId) return;
    setLabOrdersLoading(true);
    try {
      const data = await labApi.getLabOrdersByEncounter(eId);
      setLabOrders(data || []);
    } catch (err) {
      console.error('Failed to fetch lab orders', err);
    } finally {
      setLabOrdersLoading(false);
    }
  }, []);

  // Fetch RIS orders list
  const fetchRisOrders = useCallback(async (eId) => {
    if (!eId) return;
    setRisOrdersLoading(true);
    try {
      const data = await risApi.getOrdersByEncounter(eId);
      setRisOrders(data || []);
    } catch (err) {
      console.error('Failed to fetch ris orders', err);
    } finally {
      setRisOrdersLoading(false);
    }
  }, []);

  // Fetch RIS modalities
  const fetchRisModalities = useCallback(async () => {
    try {
      const data = await risApi.getModalities();
      setRisModalities(data || []);
    } catch (err) {
      console.error('Failed to fetch ris modalities', err);
    }
  }, []);

  // Initial load
  useEffect(() => {
    fetchRisModalities();
  }, [fetchRisModalities]);

  useEffect(() => {
    if (activeEncounterId) {
      fetchEncounterDetails(activeEncounterId);
      fetchPrescriptions(activeEncounterId);
      fetchLabOrders(activeEncounterId);
      fetchRisOrders(activeEncounterId);
    } else if (patientId) {
      fetchPatientDetails(patientId);
    }
  }, [activeEncounterId, patientId, fetchEncounterDetails, fetchPatientDetails, fetchPrescriptions, fetchLabOrders, fetchRisOrders]);

  // Fetch patient medical history list
  const handleOpenHistory = async () => {
    const pId = patientId || (encounter && encounter.patientId);
    if (!pId) return;
    
    setHistoryOpen(true);
    setHistoryLoading(true);
    try {
      const data = await emrApi.getPatientEncounters(pId);
      setPatientHistory(Array.isArray(data) ? data : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải lịch sử khám',
        description: 'Không thể truy cập lịch sử bệnh án bệnh nhân.'
      });
    } finally {
      setHistoryLoading(false);
    }
  };

  // ICD-10 auto-complete search
  const handleIcdSearch = async (value) => {
    if (!value || value.trim().length < 2) {
      setIcdSearchList([]);
      return;
    }
    setIcdSearching(true);
    try {
      const list = await icd10Api.getAll(value);
      setIcdSearchList(Array.isArray(list) ? list : []);
    } catch (err) {
      console.error('Failed to search ICD-10', err);
    } finally {
      setIcdSearching(false);
    }
  };

  // Add diagnosis to EMR
  const [diagForm] = Form.useForm();
  const handleAddDiagnosis = async (values) => {
    if (!activeEncounterId) {
      notification.warning({
        message: 'Yêu cầu lưu nháp trước',
        description: 'Vui lòng nhấn "Lưu nháp" để khởi tạo bệnh án trước khi thêm chẩn đoán.'
      });
      return;
    }
    try {
      const code = values.icd10;
      const matched = icdSearchList.find(i => i.code === code);
      const data = {
        icd10Code: code,
        diagnosisName: matched ? matched.description : values.diagnosisName,
        isPrimary: values.isPrimary || false,
        notes: values.notes
      };

      const res = await emrApi.addDiagnosis(activeEncounterId, data);
      notification.success({ message: 'Đã thêm chẩn đoán' });
      diagForm.resetFields();
      setDiagnoses(prev => {
        // If the new one is primary, mark all existing ones as not primary
        if (data.isPrimary) {
          return [...prev.map(d => ({ ...d, isPrimary: false })), res];
        }
        return [...prev, res];
      });
    } catch (err) {
      notification.error({
        message: 'Lỗi thêm chẩn đoán',
        description: err.response?.data?.message || 'Không thể lưu chẩn đoán.'
      });
    }
  };

  // Medicine search & prescription management
  const [prescForm] = Form.useForm();
  const [creatingPrescription, setCreatingPrescription] = useState(false);

  const handleMedicineSearch = async (value) => {
    if (!value || value.trim().length < 2) {
      setMedicineSearchList([]);
      return;
    }
    setMedicineSearching(true);
    try {
      const list = await medicineApi.getAll(value);
      setMedicineSearchList(Array.isArray(list) ? list : []);
    } catch (err) {
      console.error('Failed to search medicines', err);
    } finally {
      setMedicineSearching(false);
    }
  };

  const handleAddPrescription = async (values) => {
    if (!activeEncounterId) {
      notification.warning({
        message: 'Yêu cầu lưu nháp trước',
        description: 'Vui lòng nhấn "Lưu nháp" để khởi tạo bệnh án trước khi kê đơn thuốc.'
      });
      return;
    }

    setCreatingPrescription(true);
    try {
      const items = (values.items || []).map(item => ({
        medicineId: item.medicineId,
        dosage: item.dosage,
        frequency: item.frequency,
        durationDays: parseInt(item.durationDays),
        quantity: parseInt(item.quantity),
        instructions: item.instructions || '',
        isSubstituteAllowed: item.isSubstituteAllowed || false
      }));

      if (items.length === 0) {
        notification.warning({ message: 'Vui lòng thêm ít nhất một thuốc vào đơn' });
        setCreatingPrescription(false);
        return;
      }

      const payload = {
        encounterId: activeEncounterId,
        patientId: encounter ? encounter.patientId : parseInt(patientId),
        doctorId: user.profileId,
        notes: values.notes || '',
        items
      };

      await prescriptionApi.createPrescription(payload);
      notification.success({ message: 'Kê đơn thuốc thành công' });
      prescForm.resetFields();
      fetchPrescriptions(activeEncounterId);
    } catch (err) {
      notification.error({
        message: 'Lỗi kê đơn thuốc',
        description: err.response?.data?.message || 'Không thể tạo đơn thuốc.'
      });
    } finally {
      setCreatingPrescription(false);
    }
  };

  const handleCancelPrescription = async (prescId) => {
    try {
      await prescriptionApi.cancelPrescription(prescId);
      notification.success({ message: 'Đã hủy đơn thuốc' });
      fetchPrescriptions(activeEncounterId);
    } catch (err) {
      notification.error({
        message: 'Lỗi hủy đơn thuốc',
        description: err.response?.data?.message || 'Không thể hủy đơn thuốc.'
      });
    }
  };

  // Lab Order management
  const [labForm] = Form.useForm();
  
  const handleLabSearch = async (value) => {
    if (!value || value.trim().length < 2) {
      setLabCatalogList([]);
      return;
    }
    setCatalogSearching(true);
    try {
      const list = await labApi.getTestCatalog(value);
      setLabCatalogList(Array.isArray(list) ? list : []);
    } catch (err) {
      console.error('Failed to search lab test catalog', err);
    } finally {
      setCatalogSearching(false);
    }
  };

  const handleCreateLabOrder = async (values) => {
    if (!activeEncounterId) {
      notification.warning({
        message: 'Yêu cầu lưu nháp trước',
        description: 'Vui lòng nhấn "Lưu nháp" để khởi tạo bệnh án trước khi chỉ định xét nghiệm.'
      });
      return;
    }
    setOrderingLab(true);
    try {
      const payload = {
        encounterId: activeEncounterId,
        testCode: values.testCode,
        priority: values.priority || 'ROUTINE',
        notes: values.notes || ''
      };
      await labApi.createLabOrder(payload);
      notification.success({ message: 'Chỉ định xét nghiệm thành công' });
      labForm.resetFields();
      fetchLabOrders(activeEncounterId);
    } catch (err) {
      notification.error({
        message: 'Lỗi chỉ định xét nghiệm',
        description: err.response?.data?.message || 'Không thể tạo yêu cầu xét nghiệm.'
      });
    } finally {
      setOrderingLab(false);
    }
  };

  const handleCancelLabOrder = async (orderId) => {
    try {
      await labApi.cancelLabOrder(orderId);
      notification.success({ message: 'Đã hủy chỉ định xét nghiệm' });
      fetchLabOrders(activeEncounterId);
    } catch (err) {
      notification.error({
        message: 'Lỗi hủy chỉ định',
        description: err.response?.data?.message || 'Không thể hủy chỉ định xét nghiệm.'
      });
    }
  };

  const handleCreateRisOrder = async (values) => {
    if (!activeEncounterId) {
      notification.warning({
        message: 'Yêu cầu lưu nháp trước',
        description: 'Vui lòng nhấn "Lưu nháp" để khởi tạo bệnh án trước khi chỉ định chụp chiếu CĐHA.'
      });
      return;
    }
    setOrderingRis(true);
    try {
      const payload = {
        encounterId: activeEncounterId,
        patientId: encounter ? encounter.patientId : parseInt(patientId),
        doctorId: user.profileId,
        modalityCode: values.modalityCode,
        bodyPart: values.bodyPart,
        clinicalIndication: values.clinicalIndication,
        priority: values.priority || 'ROUTINE',
        notes: values.notes || ''
      };
      await risApi.createImagingOrder(payload);
      notification.success({ message: 'Chỉ định chẩn đoán hình ảnh thành công' });
      risForm.resetFields();
      fetchRisOrders(activeEncounterId);
    } catch (err) {
      notification.error({
        message: 'Lỗi chỉ định CĐHA',
        description: err.response?.data?.message || 'Không thể tạo yêu cầu chỉ định CĐHA.'
      });
    } finally {
      setOrderingRis(false);
    }
  };

  const handleCancelRisOrder = async (orderId) => {
    try {
      await risApi.cancelOrder(orderId);
      notification.success({ message: 'Đã hủy chỉ định chẩn đoán hình ảnh' });
      fetchRisOrders(activeEncounterId);
    } catch (err) {
      notification.error({
        message: 'Lỗi hủy chỉ định',
        description: err.response?.data?.message || 'Không thể hủy chỉ định CĐHA.'
      });
    }
  };

  // Save Draft (Creates encounter or updates text fields/vitals)
  const handleSaveDraft = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);

      let currentEId = activeEncounterId;

      // 1. Create encounter if not exists
      if (!currentEId) {
        const encounterPayload = {
          patientId: parseInt(patientId),
          doctorId: user.profileId,
          appointmentId: appointmentId ? parseInt(appointmentId) : null,
          chiefComplaint: values.chiefComplaint,
          historyOfPresentIllness: values.historyOfPresentIllness,
          pastMedicalHistory: values.pastMedicalHistory,
          diagnosisSummary: values.diagnosisSummary
        };

        const res = await emrApi.createEncounter(encounterPayload);
        currentEId = res.id;
        setActiveEncounterId(res.id);
        notification.success({
          message: 'Khởi tạo hồ sơ bệnh án thành công',
          description: `Đã tạo bệnh án mã: ${res.encounterNumber}`
        });
      } else {
        // (Optional: Implement endpoint to update encounter text values in future if needed)
      }

      // 2. Save Vital Signs if values are present
      if (values.heightCm || values.weightKg || values.temperature) {
        const vitalsPayload = {
          heightCm: values.heightCm,
          weightKg: values.weightKg,
          temperature: values.temperature,
          pulse: values.pulse,
          respiratoryRate: values.respiratoryRate,
          systolicBp: values.systolicBp,
          diastolicBp: values.diastolicBp
        };
        await emrApi.addVitalSigns(currentEId, vitalsPayload);
        notification.success({ message: 'Đã lưu chỉ số sinh tồn' });
      }

      // 3. Save SOAP note if chiefComplaint or notes are added
      if (values.soapContent) {
        await emrApi.addClinicalNote(currentEId, {
          noteType: 'SOAP',
          content: values.soapContent
        });
        form.setFieldValue('soapContent', '');
        notification.success({ message: 'Đã lưu ghi chú SOAP' });
      }

      // Reload full detail
      fetchEncounterDetails(currentEId);

    } catch (err) {
      notification.error({
        message: 'Lỗi lưu thông tin',
        description: err.response?.data?.message || 'Vui lòng kiểm tra lại các trường bắt buộc.'
      });
    } finally {
      setSaving(false);
    }
  };

  // Complete Examination
  const handleCompleteExam = async () => {
    if (!activeEncounterId) {
      notification.warning({
        message: 'Buổi khám chưa khởi tạo',
        description: 'Vui lòng lưu nháp hoặc điền thông tin trước khi hoàn thành.'
      });
      return;
    }

    try {
      setSaving(true);
      // Save any pending text/vitals first
      await handleSaveDraft();
      
      // Complete encounter
      await emrApi.completeEncounter(activeEncounterId);
      
      // If we came from queue list, automatically complete queue ticket
      if (ticketId) {
        try {
          await queueApi.completeTicket(parseInt(ticketId));
        } catch (queueErr) {
          console.warn('Queue ticket auto-complete failed (probably already completed):', queueErr);
        }
      }

      notification.success({
        message: 'Hoàn thành khám bệnh',
        description: 'Bệnh án đã được khóa (COMPLETED) và lưu trữ.'
      });

      // Redirect to Doctor Patients list
      navigate('/doctor/patients');
    } catch (err) {
      notification.error({
        message: 'Lỗi hoàn thành khám',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    } finally {
      setSaving(false);
    }
  };

  const isCompleted = encounter?.status === 'COMPLETED';

  return (
    <div className="doctor-exam-container">
      <div className="page-header-flex" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Space>
          <Button icon={<ArrowLeftOutlined />} onClick={() => navigate(-1)}>Quay lại</Button>
          <div>
            <Title level={3} className="page-title" style={{ margin: 0 }}>
              {isCompleted ? 'Chi tiết bệnh án' : 'Phòng khám lâm sàng & Điều trị'}
            </Title>
            <Text type="secondary">
              Ghi nhận tình trạng bệnh nhân, chỉ số sinh tồn, chẩn đoán bệnh học ICD-10 và hoàn tất buổi khám.
            </Text>
          </div>
        </Space>
        <Space>
          <Button icon={<HistoryOutlined />} onClick={handleOpenHistory}>
            Lịch sử khám cũ
          </Button>
          {!isCompleted && (
            <>
              <Button type="default" icon={<SaveOutlined />} onClick={handleSaveDraft} loading={saving}>
                Lưu nháp
              </Button>
              <Button type="primary" icon={<CheckCircleOutlined />} onClick={handleCompleteExam} loading={saving}>
                Hoàn thành khám
              </Button>
            </>
          )}
        </Space>
      </div>

      <Row gutter={[24, 24]} style={{ marginTop: 24 }}>
        {/* Left column: Patient info & Vitals */}
        <Col xs={24} lg={8}>
          <Space direction="vertical" size="middle" style={{ width: '100%' }}>
            {/* Patient Admin Profile */}
            <Card 
              title="Thông tin hành chính bệnh nhân" 
              className="glass-panel info-card" 
              loading={loadingPatient}
            >
              {patient ? (
                <Descriptions column={1} size="small" bordered>
                  <Descriptions.Item label="Họ tên">
                    <Text strong>{patient.fullName}</Text>
                  </Descriptions.Item>
                  <Descriptions.Item label="Mã BN">
                    <Text copyable>{patient.patientCode}</Text>
                  </Descriptions.Item>
                  <Descriptions.Item label="Giới tính">
                    <Tag color={patient.gender === 'Nam' ? 'blue' : 'pink'}>{patient.gender}</Tag>
                  </Descriptions.Item>
                  <Descriptions.Item label="Ngày sinh">
                    {dayjs(patient.dateOfBirth).format('DD/MM/YYYY')}
                  </Descriptions.Item>
                  <Descriptions.Item label="Số điện thoại">
                    {patient.phone}
                  </Descriptions.Item>
                  <Descriptions.Item label="Nhóm máu">
                    <Tag color="red">{patient.bloodType || 'N/A'}</Tag>
                  </Descriptions.Item>
                </Descriptions>
              ) : (
                <Empty description="Chưa chọn bệnh nhân" />
              )}
            </Card>

            {/* Vital Signs Input Card */}
            <Card title="Dấu hiệu sinh tồn" className="glass-panel vital-card">
              <Form form={form} layout="vertical" disabled={isCompleted}>
                <Row gutter={16}>
                  <Col span={12}>
                    <Form.Item label="Chiều cao (cm)" name="heightCm">
                      <InputNumber min={30} max={250} style={{ width: '100%' }} />
                    </Form.Item>
                  </Col>
                  <Col span={12}>
                    <Form.Item label="Cân nặng (kg)" name="weightKg">
                      <InputNumber min={2} max={300} style={{ width: '100%' }} />
                    </Form.Item>
                  </Col>
                </Row>
                <Row gutter={16}>
                  <Col span={12}>
                    <Form.Item label="BMI" name="bmi">
                      <InputNumber disabled style={{ width: '100%', color: '#333' }} />
                    </Form.Item>
                  </Col>
                  <Col span={12}>
                    <Form.Item label="Nhiệt độ (°C)" name="temperature">
                      <InputNumber min={34} max={43} step={0.1} style={{ width: '100%' }} />
                    </Form.Item>
                  </Col>
                </Row>
                <Row gutter={16}>
                  <Col span={12}>
                    <Form.Item label="Nhịp tim (lần/p)" name="pulse">
                      <InputNumber min={30} max={200} style={{ width: '100%' }} />
                    </Form.Item>
                  </Col>
                  <Col span={12}>
                    <Form.Item label="Nhịp thở (lần/p)" name="respiratoryRate">
                      <InputNumber min={8} max={60} style={{ width: '100%' }} />
                    </Form.Item>
                  </Col>
                </Row>
                <Row gutter={16}>
                  <Col span={12}>
                    <Form.Item label="HA tâm thu (mmHg)" name="systolicBp">
                      <InputNumber min={50} max={250} style={{ width: '100%' }} />
                    </Form.Item>
                  </Col>
                  <Col span={12}>
                    <Form.Item label="HA tâm trương (mmHg)" name="diastolicBp">
                      <InputNumber min={30} max={150} style={{ width: '100%' }} />
                    </Form.Item>
                  </Col>
                </Row>
              </Form>
            </Card>
          </Space>
        </Col>

        {/* Right column: Clinical records (SOAP notes, Diagnoses) */}
        <Col xs={24} lg={16}>
          <Card className="glass-panel main-panel-card" loading={loadingEncounter}>
            <Tabs defaultActiveKey="1" className="exam-tabs">
              
              {/* Tab 1: Clinical Notes */}
              <TabPane tab={<span><FileTextOutlined />Khám lâm sàng & Tiền sử</span>} key="1">
                <Form form={form} layout="vertical" disabled={isCompleted}>
                  <Form.Item label="Lý do vào viện (Chief Complaint)" name="chiefComplaint" rules={[{ required: true, message: 'Vui lòng nhập lý do khám' }]}>
                    <TextArea rows={3} placeholder="Ví dụ: Bệnh nhân đau bụng thượng vị lan sang hông..." />
                  </Form.Item>
                  <Form.Item label="Bệnh sử hiện tại (History of Present Illness)" name="historyOfPresentIllness">
                    <TextArea rows={4} placeholder="Diễn biến cơn đau, các thuốc đã sử dụng tại nhà..." />
                  </Form.Item>
                  <Form.Item label="Tiền sử bệnh lý (Past Medical History)" name="pastMedicalHistory">
                    <TextArea rows={3} placeholder="Các bệnh lý nền đã mắc, tiền sử phẫu thuật..." />
                  </Form.Item>
                  
                  {!isCompleted && (
                    <Form.Item label="Thêm Ghi chú tiến trình khám (SOAP Note)" name="soapContent">
                      <TextArea rows={4} placeholder="Nhập ghi chú dạng SOAP hoặc hướng dẫn chăm sóc điều dưỡng..." />
                    </Form.Item>
                  )}
                </Form>

                {encounter && encounter.clinicalNotes && encounter.clinicalNotes.length > 0 && (
                  <div style={{ marginTop: 24 }}>
                    <Divider orientation="left">Nhật ký/Ghi chú tiến trình lâm sàng</Divider>
                    <List
                      dataSource={encounter.clinicalNotes}
                      renderItem={note => (
                        <List.Item>
                          <Card size="small" style={{ width: '100%' }} title={<Tag color="blue">{note.noteType}</Tag>}>
                            <pre style={{ margin: 0, whiteSpace: 'pre-wrap', fontFamily: 'inherit' }}>{note.content}</pre>
                            <div style={{ marginTop: 8, textAlign: 'right' }}>
                              <Text type="secondary" style={{ fontSize: '0.8rem' }}>
                                Người ghi: {note.createdBy} - {dayjs(note.createdAt).format('DD/MM/YYYY HH:mm')}
                              </Text>
                            </div>
                          </Card>
                        </List.Item>
                      )}
                    />
                  </div>
                )}
              </TabPane>

              {/* Tab 2: ICD-10 Diagnoses */}
              <TabPane tab={<span><MedicineBoxOutlined />Chẩn đoán ICD-10</span>} key="2">
                <Card title="Thêm mã chẩn đoán bệnh học" size="small" style={{ marginBottom: 24 }} disabled={isCompleted}>
                  <Form form={diagForm} layout="vertical" onFinish={handleAddDiagnosis} disabled={isCompleted}>
                    <Row gutter={16}>
                      <Col span={12}>
                        <Form.Item 
                          label="Tìm kiếm mã bệnh học ICD-10" 
                          name="icd10" 
                          rules={[{ required: true, message: 'Vui lòng chọn mã ICD-10' }]}
                        >
                          <Select
                            showSearch
                            placeholder="Nhập tên bệnh hoặc mã để tra cứu..."
                            defaultActiveFirstOption={false}
                            showArrow={false}
                            filterOption={false}
                            onSearch={handleIcdSearch}
                            notFoundContent={icdSearching ? 'Đang tìm kiếm...' : 'Không tìm thấy kết quả'}
                            onChange={(val) => {
                              const item = icdSearchList.find(i => i.code === val);
                              if (item) diagForm.setFieldValue('diagnosisName', item.description);
                            }}
                          >
                            {icdSearchList.map(item => (
                              <Select.Option key={item.code} value={item.code}>
                                <Tag color="blue">{item.code}</Tag> {item.description}
                              </Select.Option>
                            ))}
                          </Select>
                        </Form.Item>
                      </Col>
                      <Col span={12}>
                        <Form.Item 
                          label="Tên bệnh lý chẩn đoán" 
                          name="diagnosisName" 
                          rules={[{ required: true, message: 'Tên bệnh không được trống' }]}
                        >
                          <Input />
                        </Form.Item>
                      </Col>
                    </Row>
                    
                    <Form.Item name="isPrimary" valuePropName="checked">
                      <Checkbox>Đây là chẩn đoán bệnh chính (Primary Diagnosis)</Checkbox>
                    </Form.Item>

                    <Form.Item label="Ghi chú chi tiết thêm chẩn đoán" name="notes">
                      <TextArea rows={2} placeholder="Các lưu ý hoặc biến chứng kèm theo..." />
                    </Form.Item>

                    <Form.Item style={{ margin: 0 }}>
                      <Button type="dashed" htmlType="submit" icon={<PlusOutlined />} block>
                        Thêm chẩn đoán vào bệnh án
                      </Button>
                    </Form.Item>
                  </Form>
                </Card>

                {/* Diagnoses Table */}
                <Divider orientation="left">Danh sách chẩn đoán trong hồ sơ</Divider>
                <Table
                  dataSource={diagnoses}
                  rowKey="id"
                  pagination={false}
                  size="small"
                  columns={[
                    {
                      title: 'Mã ICD-10',
                      dataIndex: 'icd10Code',
                      key: 'icd10Code',
                      render: (code) => <Tag color="blue" style={{ fontSize: '0.95rem' }}>{code}</Tag>
                    },
                    {
                      title: 'Tên bệnh học',
                      dataIndex: 'diagnosisName',
                      key: 'diagnosisName',
                      render: (name) => <Text strong>{name}</Text>
                    },
                    {
                      title: 'Tính chất',
                      dataIndex: 'isPrimary',
                      key: 'isPrimary',
                      render: (isPrimary) => isPrimary ? <Tag color="red">Chính</Tag> : <Tag>Phụ</Tag>
                    },
                    {
                      title: 'Ghi chú',
                      dataIndex: 'notes',
                      key: 'notes'
                    }
                  ]}
                />
              </TabPane>

              {/* Tab 3: Prescriptions */}
              <TabPane tab={<span><MedicineBoxOutlined />Đơn thuốc điện tử</span>} key="3">
                <Card title="Kê đơn thuốc mới" size="small" style={{ marginBottom: 24 }} disabled={isCompleted}>
                  <Form form={prescForm} layout="vertical" onFinish={handleAddPrescription} disabled={isCompleted}>
                    <Form.List name="items">
                      {(fields, { add, remove }) => (
                        <>
                          {fields.map(({ key, name, ...restField }) => (
                            <Space key={key} style={{ display: 'flex', marginBottom: 8, alignItems: 'baseline' }} align="baseline">
                              <Form.Item
                                {...restField}
                                name={[name, 'medicineId']}
                                rules={[{ required: true, message: 'Vui lòng chọn thuốc' }]}
                                style={{ width: 220 }}
                              >
                                <Select
                                  showSearch
                                  placeholder="Chọn thuốc..."
                                  defaultActiveFirstOption={false}
                                  showArrow={false}
                                  filterOption={false}
                                  onSearch={handleMedicineSearch}
                                  notFoundContent={medicineSearching ? 'Đang tìm...' : null}
                                >
                                  {medicineSearchList.map(m => (
                                    <Select.Option key={m.id} value={m.id}>
                                      {m.name} ({m.unit})
                                    </Select.Option>
                                  ))}
                                </Select>
                              </Form.Item>
                              <Form.Item
                                {...restField}
                                name={[name, 'dosage']}
                                rules={[{ required: true, message: 'Liều lượng' }]}
                                style={{ width: 100 }}
                              >
                                <Input placeholder="Liều lượng (VD: 500mg)" />
                              </Form.Item>
                              <Form.Item
                                {...restField}
                                name={[name, 'frequency']}
                                rules={[{ required: true, message: 'Tần suất' }]}
                                style={{ width: 120 }}
                              >
                                <Input placeholder="Tần suất (VD: 2 lần/ngày)" />
                              </Form.Item>
                              <Form.Item
                                {...restField}
                                name={[name, 'durationDays']}
                                rules={[{ required: true, message: 'Số ngày' }]}
                                style={{ width: 80 }}
                              >
                                <InputNumber min={1} placeholder="Ngày" style={{ width: '100%' }} />
                              </Form.Item>
                              <Form.Item
                                {...restField}
                                name={[name, 'quantity']}
                                rules={[{ required: true, message: 'Số lượng' }]}
                                style={{ width: 80 }}
                              >
                                <InputNumber min={1} placeholder="SL" style={{ width: '100%' }} />
                              </Form.Item>
                              <Form.Item
                                {...restField}
                                name={[name, 'instructions']}
                                style={{ width: 150 }}
                              >
                                <Input placeholder="HDSD (uống sau ăn...)" />
                              </Form.Item>
                              <Form.Item
                                {...restField}
                                name={[name, 'isSubstituteAllowed']}
                                valuePropName="checked"
                                style={{ width: 110 }}
                              >
                                <Checkbox>Thay thế</Checkbox>
                              </Form.Item>
                              <DeleteOutlined onClick={() => remove(name)} style={{ color: 'red' }} />
                            </Space>
                          ))}
                          <Form.Item>
                            <Button type="dashed" onClick={() => add()} block icon={<PlusOutlined />}>
                              Thêm thuốc vào đơn
                            </Button>
                          </Form.Item>
                        </>
                      )}
                    </Form.List>

                    <Form.Item label="Ghi chú đơn thuốc (cho Dược sĩ)" name="notes">
                      <TextArea rows={2} placeholder="Ghi chú thêm về cách phối hợp thuốc hoặc dặn dò đặc biệt..." />
                    </Form.Item>

                    <Form.Item style={{ margin: 0 }}>
                      <Button type="primary" htmlType="submit" loading={creatingPrescription} block icon={<SaveOutlined />}>
                        Xác nhận kê đơn thuốc
                      </Button>
                    </Form.Item>
                  </Form>
                </Card>

                {/* Prescriptions List */}
                <Divider orientation="left">Danh sách đơn thuốc đã kê trong lượt khám</Divider>
                {prescriptionLoading ? (
                  <div style={{ textAlign: 'center', padding: 20 }}>Đang tải danh sách đơn thuốc...</div>
                ) : prescriptions.length > 0 ? (
                  <List
                    dataSource={prescriptions}
                    renderItem={presc => (
                      <Card
                        size="small"
                        title={
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                            <span>Mã đơn: <Text strong style={{ color: '#1890ff' }}>{presc.prescriptionNo}</Text></span>
                            <Space>
                              <Tag color={
                                presc.status === 'PENDING' ? 'orange' :
                                presc.status === 'DISPENSED' ? 'green' :
                                presc.status === 'PARTIALLY_DISPENSED' ? 'blue' : 'red'
                              }>
                                {presc.status}
                              </Tag>
                              {presc.status === 'PENDING' && !isCompleted && (
                                <Button 
                                  danger 
                                  size="small" 
                                  icon={<DeleteOutlined />} 
                                  onClick={() => handleCancelPrescription(presc.id)}
                                >
                                  Hủy đơn
                                </Button>
                              )}
                            </Space>
                          </div>
                        }
                        style={{ marginBottom: 16 }}
                      >
                        <Table
                          dataSource={presc.items}
                          rowKey="id"
                          pagination={false}
                          size="small"
                          columns={[
                            { title: 'Tên thuốc', dataIndex: 'medicineName', key: 'medicineName' },
                            { title: 'Liều lượng', dataIndex: 'dosage', key: 'dosage' },
                            { title: 'Tần suất', dataIndex: 'frequency', key: 'frequency' },
                            { title: 'Số ngày', dataIndex: 'durationDays', key: 'durationDays', render: d => `${d} ngày` },
                            { title: 'SL', dataIndex: 'quantity', key: 'quantity', render: (q, record) => `${q} ${record.unit}` },
                            { title: 'Hướng dẫn sử dụng', dataIndex: 'instructions', key: 'instructions' }
                          ]}
                        />
                        {presc.notes && (
                          <div style={{ marginTop: 8 }}>
                            <Text type="secondary"><strong>Ghi chú:</strong> {presc.notes}</Text>
                          </div>
                        )}
                      </Card>
                    )}
                  />
                ) : (
                  <Empty description="Chưa có đơn thuốc nào được kê cho lượt khám này." />
                )}
              </TabPane>

              {/* Tab 4: Laboratory Indicators & Orders */}
              <TabPane tab={<span><ExperimentOutlined />Chỉ định cận lâm sàng (LIS)</span>} key="4">
                <Card title="Chỉ định xét nghiệm mới" size="small" style={{ marginBottom: 24 }} disabled={isCompleted}>
                  <Form form={labForm} layout="vertical" onFinish={handleCreateLabOrder} disabled={isCompleted}>
                    <Row gutter={16}>
                      <Col span={12}>
                        <Form.Item 
                          label="Tìm kiếm dịch vụ xét nghiệm" 
                          name="testCode" 
                          rules={[{ required: true, message: 'Vui lòng chọn loại xét nghiệm' }]}
                        >
                          <Select
                            showSearch
                            placeholder="Nhập tên hoặc mã xét nghiệm (Glucose, CBC...)..."
                            defaultActiveFirstOption={false}
                            showArrow={false}
                            filterOption={false}
                            onSearch={handleLabSearch}
                            notFoundContent={catalogSearching ? 'Đang tìm kiếm...' : 'Không tìm thấy'}
                          >
                            {labCatalogList.map(item => (
                              <Select.Option key={item.testCode} value={item.testCode}>
                                {item.testName} ({item.testCode}) - {item.price?.toLocaleString()}đ
                              </Select.Option>
                            ))}
                          </Select>
                        </Form.Item>
                      </Col>
                      <Col span={12}>
                        <Form.Item 
                          label="Độ ưu tiên" 
                          name="priority"
                          initialValue="ROUTINE"
                        >
                          <Select>
                            <Select.Option value="ROUTINE">Thường quy (ROUTINE)</Select.Option>
                            <Select.Option value="URGENT">Khẩn (URGENT)</Select.Option>
                            <Select.Option value="STAT">Cấp cứu (STAT)</Select.Option>
                          </Select>
                        </Form.Item>
                      </Col>
                    </Row>

                    <Form.Item label="Ghi chú lâm sàng cho phòng xét nghiệm" name="notes">
                      <TextArea rows={2} placeholder="Các biểu hiện lâm sàng hoặc lưu ý đặc biệt..." />
                    </Form.Item>

                    <Form.Item style={{ margin: 0 }}>
                      <Button type="primary" htmlType="submit" loading={orderingLab} block icon={<PlusOutlined />} disabled={isCompleted}>
                        Xác nhận chỉ định xét nghiệm
                      </Button>
                    </Form.Item>
                  </Form>
                </Card>

                {/* Lab Orders List */}
                <Divider orientation="left">Kết quả xét nghiệm cận lâm sàng đã chỉ định</Divider>
                {labOrdersLoading ? (
                  <div style={{ textAlign: 'center', padding: 20 }}>Đang tải danh sách xét nghiệm...</div>
                ) : labOrders.length > 0 ? (
                  <List
                    dataSource={labOrders}
                    renderItem={order => (
                      <Card
                        size="small"
                        title={
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                            <span>Mã chỉ định: <Text strong style={{ color: '#1890ff' }}>{order.orderCode}</Text></span>
                            <Space>
                              <Tag color={
                                order.status === 'ORDERED' ? 'gold' :
                                order.status === 'COLLECTED' ? 'cyan' :
                                order.status === 'IN_PROGRESS' ? 'blue' :
                                order.status === 'COMPLETED' ? 'green' : 'red'
                              }>
                                {order.status}
                              </Tag>
                              {order.status === 'ORDERED' && !isCompleted && (
                                <Button 
                                  danger 
                                  size="small" 
                                  icon={<DeleteOutlined />} 
                                  onClick={() => handleCancelLabOrder(order.id)}
                                >
                                  Hủy chỉ định
                                </Button>
                              )}
                            </Space>
                          </div>
                        }
                        style={{ marginBottom: 16 }}
                      >
                        <Descriptions size="small" bordered column={2}>
                          <Descriptions.Item label="Tên xét nghiệm" span={2}>
                            <Text strong>{order.testName}</Text> <Text type="secondary">({order.testCode})</Text>
                          </Descriptions.Item>
                          <Descriptions.Item label="Bệnh phẩm">{order.sampleType || 'Chờ lấy mẫu'}</Descriptions.Item>
                          <Descriptions.Item label="Độ ưu tiên">
                            {order.priority === 'STAT' ? <Tag color="red">Cấp cứu</Tag> : order.priority === 'URGENT' ? <Tag color="orange">Khẩn</Tag> : <Tag>Thường quy</Tag>}
                          </Descriptions.Item>
                          {order.status === 'COMPLETED' && order.result && (
                            <>
                              <Descriptions.Item label="Trị số đo được" span={2}>
                                <span style={{ 
                                  fontWeight: 'bold', 
                                  fontSize: '1.2rem',
                                  color: order.result.isAbnormal ? '#cf1322' : 'green' 
                                }}>
                                  {order.result.resultValue}
                                </span>{' '}
                                <Text strong>{order.result.unit}</Text>{' '}
                                {order.result.isAbnormal && (
                                  <Tag color={order.result.abnormalFlag === 'CRITICAL' ? 'red' : 'volcano'}>
                                    {order.result.abnormalFlag}
                                  </Tag>
                                )}
                              </Descriptions.Item>
                              <Descriptions.Item label="Khoảng tham chiếu">{order.result.referenceRange}</Descriptions.Item>
                              <Descriptions.Item label="Ngày thực hiện">{dayjs(order.completedAt).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
                              {order.result.interpretedText && (
                                <Descriptions.Item label="Nhận định chuyên môn" span={2}>
                                  <span style={{ fontStyle: 'italic' }}>{order.result.interpretedText}</span>
                                </Descriptions.Item>
                              )}
                            </>
                          )}
                        </Descriptions>
                      </Card>
                    )}
                  />
                ) : (
                  <Empty description="Chưa chỉ định cận lâm sàng nào cho đợt khám này." />
                )}
              </TabPane>

              {/* Tab 5: Chỉ định chẩn đoán hình ảnh (RIS) */}
              <TabPane tab={<span><FileImageOutlined />Chỉ định CĐHA (RIS)</span>} key="5">
                <Card title="Chỉ định chẩn đoán hình ảnh mới" size="small" style={{ marginBottom: 24 }} disabled={isCompleted}>
                  <Form form={risForm} layout="vertical" onFinish={handleCreateRisOrder} disabled={isCompleted}>
                    <Row gutter={16}>
                      <Col span={8}>
                        <Form.Item 
                          label="Chọn phương pháp chụp chiếu" 
                          name="modalityCode" 
                          rules={[{ required: true, message: 'Vui lòng chọn kỹ thuật chụp chiếu' }]}
                        >
                          <Select placeholder="Chọn kỹ thuật chụp (MRI, CT, XRAY...)">
                            {risModalities.map(m => (
                              <Select.Option key={m.modalityCode} value={m.modalityCode}>
                                {m.modalityName} ({m.modalityCode}) - {m.price?.toLocaleString()}đ
                              </Select.Option>
                            ))}
                          </Select>
                        </Form.Item>
                      </Col>
                      <Col span={8}>
                        <Form.Item 
                          label="Bộ phận cần chụp" 
                          name="bodyPart"
                          rules={[{ required: true, message: 'Vui lòng nhập vị trí/bộ phận chụp' }]}
                        >
                          <Input placeholder="Ví dụ: Sọ não, cột sống thắt lưng, ổ bụng..." />
                        </Form.Item>
                      </Col>
                      <Col span={8}>
                        <Form.Item 
                          label="Độ ưu tiên" 
                          name="priority"
                          initialValue="ROUTINE"
                        >
                          <Select>
                            <Select.Option value="ROUTINE">Thường quy (ROUTINE)</Select.Option>
                            <Select.Option value="URGENT">Khẩn (URGENT)</Select.Option>
                            <Select.Option value="STAT">Cấp cứu (STAT)</Select.Option>
                          </Select>
                        </Form.Item>
                      </Col>
                    </Row>

                    <Form.Item label="Chỉ định lâm sàng (Lý do chụp)" name="clinicalIndication">
                      <TextArea rows={2} placeholder="Nêu biểu hiện lâm sàng hoặc chẩn đoán sơ bộ..." />
                    </Form.Item>

                    <Form.Item label="Ghi chú lâm sàng cho phòng CĐHA" name="notes">
                      <TextArea rows={2} placeholder="Các lưu ý đặc biệt đối với bệnh nhân..." />
                    </Form.Item>

                    <Form.Item style={{ margin: 0 }}>
                      <Button type="primary" htmlType="submit" loading={orderingRis} block icon={<PlusOutlined />} disabled={isCompleted}>
                        Xác nhận chỉ định chẩn đoán hình ảnh
                      </Button>
                    </Form.Item>
                  </Form>
                </Card>

                {/* RIS Orders List */}
                <Divider orientation="left">Kết quả chẩn đoán hình ảnh đã chỉ định</Divider>
                {risOrdersLoading ? (
                  <div style={{ textAlign: 'center', padding: 20 }}>Đang tải danh sách chỉ định CĐHA...</div>
                ) : risOrders.length > 0 ? (
                  <List
                    dataSource={risOrders}
                    renderItem={order => (
                      <Card
                        size="small"
                        title={
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                            <span>Mã chỉ định: <Text strong style={{ color: '#722ed1' }}>{order.orderCode}</Text></span>
                            <Space>
                              <Tag color={
                                order.status === 'ORDERED' ? 'gold' :
                                order.status === 'SCHEDULED' ? 'cyan' :
                                order.status === 'IN_PROGRESS' ? 'blue' :
                                order.status === 'COMPLETED' ? 'green' : 'red'
                              }>
                                {order.status}
                              </Tag>
                              {order.status === 'ORDERED' && !isCompleted && (
                                <Button 
                                  danger 
                                  size="small" 
                                  icon={<DeleteOutlined />} 
                                  onClick={() => handleCancelRisOrder(order.id)}
                                >
                                  Hủy chỉ định
                                </Button>
                              )}
                            </Space>
                          </div>
                        }
                        style={{ marginBottom: 16 }}
                      >
                        <Descriptions size="small" bordered column={2}>
                          <Descriptions.Item label="Kỹ thuật chụp" span={2}>
                            <Text strong>{order.modalityName}</Text> <Text type="secondary">({order.modalityCode})</Text>
                          </Descriptions.Item>
                          <Descriptions.Item label="Vị trí chụp">{order.bodyPart}</Descriptions.Item>
                          <Descriptions.Item label="Mức độ ưu tiên">
                            {order.priority === 'STAT' ? <Tag color="red">Cấp cứu</Tag> : order.priority === 'URGENT' ? <Tag color="orange">Khẩn</Tag> : <Tag>Thường quy</Tag>}
                          </Descriptions.Item>
                          
                          {/* Display DICOM study metadata if exists */}
                          {order.study && (
                            <Descriptions.Item label="Thông tin PACS Study" span={2}>
                              <div><Text type="secondary">ID trạm: </Text><Text strong>{order.study.pacsUid}</Text></div>
                              <div><Text type="secondary">Study UID: </Text><Text style={{ fontSize: '0.8rem', fontFamily: 'monospace' }}>{order.study.studyUid}</Text></div>
                              <div><Text type="secondary">Dữ liệu: </Text><Text>{order.study.imageCount} ảnh ({order.study.seriesCount} series)</Text></div>
                            </Descriptions.Item>
                          )}

                          {/* Display Radiologist Report if complete */}
                          {order.status === 'COMPLETED' && order.report && (
                            <>
                              <Descriptions.Item label="Bác sĩ đọc kết quả" span={2}>
                                <Text strong>{order.report.radiologistName}</Text> (Duyệt lúc: {dayjs(order.report.validatedAt).format('DD/MM/YYYY HH:mm')})
                              </Descriptions.Item>
                              <Descriptions.Item label="Mô tả hình ảnh (Findings)" span={2}>
                                <div style={{ whiteSpace: 'pre-wrap', fontStyle: 'italic', backgroundColor: '#fafafa', padding: 8, borderRadius: 4 }}>
                                  {order.report.findings}
                                </div>
                              </Descriptions.Item>
                              <Descriptions.Item label="Kết luận chẩn đoán" span={2}>
                                <div style={{ whiteSpace: 'pre-wrap', fontWeight: 'bold', backgroundColor: '#e6f7ff', padding: 8, borderRadius: 4 }}>
                                  {order.report.impression}
                                </div>
                              </Descriptions.Item>
                              {order.report.recommendations && (
                                <Descriptions.Item label="Kiến nghị đề xuất" span={2}>
                                  <div style={{ whiteSpace: 'pre-wrap', color: '#d46b08' }}>
                                    {order.report.recommendations}
                                  </div>
                                </Descriptions.Item>
                              )}
                            </>
                          )}
                        </Descriptions>
                      </Card>
                    )}
                  />
                ) : (
                  <Empty description="Chưa chỉ định chẩn đoán hình ảnh nào cho đợt khám này." />
                )}
              </TabPane>
            </Tabs>
          </Card>
        </Col>
      </Row>

      {/* Drawer for Patient History */}
      <Drawer
        title="Lịch sử khám bệnh án cũ"
        placement="right"
        width={500}
        onClose={() => setHistoryOpen(false)}
        open={historyOpen}
      >
        {historyLoading ? (
          <div style={{ textAlign: 'center', padding: '40px 0' }}>Đang tải lịch sử khám...</div>
        ) : patientHistory.length > 0 ? (
          <List
            dataSource={patientHistory}
            renderItem={history => (
              <Card 
                size="small" 
                style={{ marginBottom: 16 }}
                title={
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span>Số BA: <Text strong>{history.encounterNumber}</Text></span>
                    <Tag color={history.status === 'COMPLETED' ? 'green' : 'orange'}>
                      {history.status}
                    </Tag>
                  </div>
                }
              >
                <p><strong>Ngày khám:</strong> {dayjs(history.encounterDate).format('DD/MM/YYYY HH:mm')}</p>
                <p><strong>Lý do khám:</strong> {history.chiefComplaint}</p>
                <p>
                  <strong>Chẩn đoán:</strong>{' '}
                  {history.diagnoses && history.diagnoses.length > 0
                    ? history.diagnoses.find(d => d.isPrimary)?.diagnosisName || history.diagnoses[0].diagnosisName
                    : 'Chưa có chẩn đoán'}
                </p>
                {history.vitalSigns && history.vitalSigns.length > 0 && (
                  <p>
                    <strong>Sinh hiệu:</strong>{' '}
                    {history.vitalSigns[0].heightCm}cm / {history.vitalSigns[0].weightKg}kg (BMI: {history.vitalSigns[0].bmi}) - HA: {history.vitalSigns[0].systolicBp}/{history.vitalSigns[0].diastolicBp}
                  </p>
                )}
              </Card>
            )}
          />
        ) : (
          <Empty description="Bệnh nhân chưa có lịch sử khám nào tại hệ thống." />
        )}
      </Drawer>
    </div>
  );
};

export default DoctorExamination;
