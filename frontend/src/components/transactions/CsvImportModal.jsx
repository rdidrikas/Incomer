import React, { useState, useRef } from 'react';
import axios from 'axios';
import { Upload, FileText, X, CheckCircle2, AlertCircle } from 'lucide-react';

const CsvImportModal = ({ isOpen, onClose, onImportSuccess }) => {
    const fileInputRef = useRef(null);
    const [file, setFile] = useState(null);
    const [isUploading, setIsUploading] = useState(false);
    const [status, setStatus] = useState(null); // 'success' | 'error' | null
    const [message, setMessage] = useState('');
    const [autoUpdateRules, setAutoUpdateRules] = useState(false);

    const userId = localStorage.getItem('userId');

    if (!isOpen) return null;

    const handleFileChange = (selectedFile) => {
        if (!selectedFile) return;

        if (!selectedFile.name.endsWith('.csv')) {
            setStatus('error');
            setMessage('Please select a valid .csv file');
            return;
        }

        setFile(selectedFile);
        setStatus(null);
        setMessage('');
    };

    const handleDrop = (e) => {
        e.preventDefault();
        if (e.dataTransfer.files && e.dataTransfer.files[0]) {
            handleFileChange(e.dataTransfer.files[0]);
        }
    };

    const handleUpload = async () => {
        if (!file) return;

        setIsUploading(true);
        setStatus(null);

        // Prepare multipart form data
        const formData = new FormData();
        formData.append('file', file);
        formData.append('userId', userId);
        formData.append('autoUpdateRules', autoUpdateRules);

        try {
            // Sends the file directly to your Spring Boot backend parser
            const response = await axios.post('/api/transaction/uploadCsv', formData, {
                headers: {
                    'Content-Type': 'multipart/form-data'
                }
            });

            setStatus('success');
            setMessage(response.data.message || 'CSV uploaded and processed successfully!');

            if (onImportSuccess) onImportSuccess();

            setTimeout(() => {
                handleResetAndClose();
            }, 1500);

        } catch (error) {
            console.error('Upload failed:', error);
            setStatus('error');
            setMessage(error.response?.data?.message || 'Failed to process CSV on server.');
        } finally {
            setIsUploading(false);
        }
    };

    const handleResetAndClose = () => {
        setFile(null);
        setStatus(null);
        setMessage('');
        onClose();
    };

    return (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
            <div className="bg-white rounded-xl shadow-2xl w-full max-w-md overflow-hidden flex flex-col">

                {/* Modal Header */}
                <div className="p-5 border-b border-slate-100 flex justify-between items-center bg-slate-50">
                    <h3 className="font-bold text-slate-800">Import Bank Statement</h3>
                    <button onClick={handleResetAndClose} className="text-slate-400 hover:text-slate-600">
                        <X size={18} />
                    </button>
                </div>

                {/* Modal Body */}
                <div className="p-6 space-y-4">
                    {/* Status Alerts */}
                    {status === 'error' && (
                        <div className="flex items-center gap-2 p-3 bg-rose-50 text-rose-700 text-sm rounded-lg border border-rose-200">
                            <AlertCircle size={18} className="flex-shrink-0" />
                            <span>{message}</span>
                        </div>
                    )}

                    {status === 'success' && (
                        <div className="flex items-center gap-2 p-3 bg-emerald-50 text-emerald-700 text-sm rounded-lg border border-emerald-200">
                            <CheckCircle2 size={18} className="flex-shrink-0" />
                            <span>{message}</span>
                        </div>
                    )}

                    {/* File Dropzone */}
                    {!file ? (
                        <div
                            onDragOver={(e) => e.preventDefault()}
                            onDrop={handleDrop}
                            onClick={() => fileInputRef.current?.click()}
                            className="border-2 border-dashed border-slate-300 rounded-xl p-8 flex flex-col items-center justify-center hover:border-blue-500 hover:bg-blue-50/50 transition-all cursor-pointer text-center group"
                        >
                            <div className="w-12 h-12 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center mb-3 group-hover:scale-110 transition-transform">
                                <Upload size={22} />
                            </div>
                            <p className="font-semibold text-slate-700 text-sm mb-1">Click or drag CSV file here</p>
                            <p className="text-xs text-slate-400">Accepts bank export files (.csv)</p>

                            <input
                                type="file"
                                ref={fileInputRef}
                                onChange={(e) => handleFileChange(e.target.files[0])}
                                accept=".csv"
                                className="hidden"
                            />
                        </div>
                    ) : (
                        /* Selected File View */
                        <div className="flex items-center justify-between p-4 bg-slate-50 rounded-xl border border-slate-200">
                            <div className="flex items-center gap-3 overflow-hidden">
                                <FileText className="text-blue-600 flex-shrink-0" size={24} />
                                <div className="truncate">
                                    <p className="text-sm font-medium text-slate-800 truncate">{file.name}</p>
                                    <p className="text-xs text-slate-400">{(file.size / 1024).toFixed(1)} KB</p>
                                </div>
                            </div>
                            <button
                                onClick={() => setFile(null)}
                                className="text-slate-400 hover:text-rose-600 transition-colors p-1"
                                disabled={isUploading}
                            >
                                <X size={18} />
                            </button>
                        </div>
                    )}
                    {/* Auto-Update Rules Checkbox */}
                    <div className="flex items-start gap-3 p-3 bg-slate-50 border border-slate-200 rounded-xl">
                        <input
                            type="checkbox"
                            id="autoUpdateRules"
                            checked={autoUpdateRules}
                            onChange={(e) => setAutoUpdateRules(e.target.checked)}
                            disabled={isUploading}
                            className="mt-0.5 h-4 w-4 text-blue-600 rounded border-slate-300 focus:ring-blue-500 cursor-pointer"
                        />
                        <label htmlFor="autoUpdateRules" className="text-xs text-slate-600 cursor-pointer select-none">
                            <span className="font-semibold text-slate-800 block mb-0.5">
                                Save missing rule definitions
                            </span>
                            Automatically create new rules when no existing matching category rule is found.
                        </label>
                    </div>
                </div>

                {/* Modal Footer */}
                <div className="p-4 border-t border-slate-100 bg-slate-50 flex justify-end gap-2">
                    <button
                        onClick={handleResetAndClose}
                        className="px-4 py-2 text-sm font-medium text-slate-600 hover:text-slate-800"
                        disabled={isUploading}
                    >
                        Cancel
                    </button>
                    <button
                        onClick={handleUpload}
                        disabled={!file || isUploading}
                        className="px-5 py-2 bg-blue-600 hover:bg-blue-700 disabled:bg-slate-300 text-white font-semibold text-sm rounded-lg shadow-sm transition-all"
                    >
                        {isUploading ? 'Uploading...' : 'Send to Server'}
                    </button>
                </div>

            </div>
        </div>
    );
};

export default CsvImportModal;